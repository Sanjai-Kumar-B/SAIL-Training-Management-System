package com.psu.training.feedback;

import com.psu.training.attendance.AttendanceService;
import com.psu.training.attendance.domain.Attendance;
import com.psu.training.common.exception.BusinessRuleException;
import com.psu.training.common.exception.NotFoundException;
import com.psu.training.employee.domain.Employee;
import com.psu.training.employee.EmployeeService;
import com.psu.training.feedback.domain.Feedback;
import com.psu.training.feedback.domain.FeedbackStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service for managing training feedback.
 * 
 * Business rules:
 * - Feedback can only be submitted if attendance exists (CRITICAL)
 * - One feedback per employee per program
 * - LIVE data only (no legacy feedback)
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final AttendanceService attendanceService;
    private final EmployeeService employeeService;
    private final com.psu.training.governance.service.ProgramLifecycleService lifecycleService;

    /**
     * Submit feedback for a program.
     * 
     * CRITICAL: Validates attendance exists before allowing feedback submission.
     */
    public Feedback submitFeedback(FeedbackRequest request) {
        log.info("Submitting feedback for employee {} in program {}",
                request.employeeId(), request.programId());

        // CRITICAL: Validate attendance exists
        if (!attendanceService.findByProgramAndEmployee(request.programId(), request.employeeId()).isPresent()) {
            throw new BusinessRuleException(
                    String.format("Cannot submit feedback: No attendance record found for employee %s in program %d",
                            request.employeeId(), request.programId()));
        }

        // Validate employee exists
        Employee employee = employeeService.findByEmployeeId(request.employeeId())
                .orElseThrow(() -> new NotFoundException("Employee not found: " + request.employeeId()));

        // Check if feedback already exists
        Optional<Feedback> existing = feedbackRepository.findByProgramIdAndEmployeeId(
                request.programId(), request.employeeId());

        if (existing.isPresent()) {
            Feedback feedback = existing.get();
            if (feedback.getStatus() == FeedbackStatus.SUBMITTED ||
                    feedback.getStatus() == FeedbackStatus.REVIEWED) {
                throw new BusinessRuleException(
                        "Feedback already submitted and cannot be modified");
            }
            // Update existing PENDING feedback
            return updateFeedback(feedback, request);
        }

        // Create new feedback with employee snapshot
        Feedback feedback = Feedback.builder()
                .programId(request.programId())
                .programCode(request.programCode())
                .programTitle(request.programTitle())
                .employeeId(employee.getEmployeeId())
                .name(employee.getName())
                .department(employee.getDepartment())
                .overallRating(request.overallRating())
                .contentRating(request.contentRating())
                .trainerRating(request.trainerRating())
                .facilitiesRating(request.facilitiesRating())
                .relevanceRating(request.relevanceRating())
                .comments(request.comments())
                .mostUseful(request.mostUseful())
                .suggestions(request.suggestions())
                .status(FeedbackStatus.SUBMITTED)
                .submittedAt(LocalDateTime.now())
                .createdBy(request.employeeId())
                .build();

        Feedback saved = feedbackRepository.save(feedback);
        if (saved == null) {
            throw new RuntimeException("Failed to save feedback");
        }

        // Update governance metrics
        FeedbackStats stats = getFeedbackStats(request.programId());
        lifecycleService.updateMetrics(request.programId(), null, null, (int) (stats.submitted() + stats.reviewed()),
                null, stats.averageRating(), null);

        return saved;
    }

    /**
     * Update existing feedback
     */
    private Feedback updateFeedback(Feedback feedback, FeedbackRequest request) {
        log.info("Updating feedback {} for employee {}", feedback.getId(), request.employeeId());

        feedback.setOverallRating(request.overallRating());
        feedback.setContentRating(request.contentRating());
        feedback.setTrainerRating(request.trainerRating());
        feedback.setFacilitiesRating(request.facilitiesRating());
        feedback.setRelevanceRating(request.relevanceRating());
        feedback.setComments(request.comments());
        feedback.setMostUseful(request.mostUseful());
        feedback.setSuggestions(request.suggestions());
        feedback.setStatus(FeedbackStatus.SUBMITTED);
        feedback.setSubmittedAt(LocalDateTime.now());
        feedback.setUpdatedBy(request.employeeId());

        Feedback saved = feedbackRepository.save(feedback);

        // Update governance metrics
        FeedbackStats stats = getFeedbackStats(feedback.getProgramId());
        lifecycleService.updateMetrics(feedback.getProgramId(), null, null,
                (int) (stats.submitted() + stats.reviewed()), null, stats.averageRating(), null);

        return saved;
    }

    /**
     * Get all feedback for a program
     */
    @Transactional(readOnly = true)
    public List<Feedback> getProgramFeedback(Long programId) {
        log.debug("Retrieving feedback for program {}", programId);
        return feedbackRepository.findByProgramId(programId);
    }

    /**
     * Get feedback statistics for a program
     */
    @Transactional(readOnly = true)
    public FeedbackStats getFeedbackStats(Long programId) {
        log.debug("Calculating feedback stats for program {}", programId);

        long total = feedbackRepository.countByProgramId(programId);
        long pending = feedbackRepository.countByProgramIdAndStatus(programId, FeedbackStatus.PENDING);
        long submitted = feedbackRepository.countByProgramIdAndStatus(programId, FeedbackStatus.SUBMITTED);
        long reviewed = feedbackRepository.countByProgramIdAndStatus(programId, FeedbackStatus.REVIEWED);

        Double avgRating = feedbackRepository.getAverageRatingByProgramId(programId);

        return new FeedbackStats(
                total,
                pending,
                submitted,
                reviewed,
                avgRating != null ? avgRating : 0.0);
    }

    /**
     * Get feedback by program and employee
     */
    @Transactional(readOnly = true)
    public Optional<Feedback> getFeedbackByProgramAndEmployee(Long programId, String employeeId) {
        log.debug("Finding feedback for program {} and employee {}", programId, employeeId);
        return feedbackRepository.findByProgramIdAndEmployeeId(programId, employeeId);
    }

    /**
     * Get employees eligible for feedback (attended but not submitted feedback)
     */
    @Transactional(readOnly = true)
    public List<EligibleEmployee> getEligibleEmployees(Long programId) {
        log.debug("Finding eligible employees for program {}", programId);

        // Get all attendees
        List<Attendance> attendances = attendanceService.getAttendanceByProgram(programId);

        // Filter out those who already submitted feedback
        return attendances.stream()
                .filter(a -> !feedbackRepository.existsByProgramIdAndEmployeeId(
                        programId, a.getEmployeeId()))
                .map(a -> new EligibleEmployee(
                        a.getEmployeeId(),
                        a.getName(),
                        null)) // Department not available in Attendance entity
                .collect(Collectors.toList());
    }

    /**
     * Statistics record
     */
    public record FeedbackStats(
            long total,
            long pending,
            long submitted,
            long reviewed,
            double averageRating) {
    }

    /**
     * Eligible employee record
     */
    public record EligibleEmployee(
            String employeeId,
            String name,
            String department) {
    }

    /**
     * Feedback request record
     */
    public record FeedbackRequest(
            Long programId,
            String programCode,
            String programTitle,
            String employeeId,
            Integer overallRating, // Required (1-5)
            Integer contentRating, // Optional (1-5)
            Integer trainerRating, // Optional (1-5)
            Integer facilitiesRating, // Optional (1-5)
            Integer relevanceRating, // Optional (1-5)
            String comments,
            String mostUseful,
            String suggestions) {
        // Validation
        public FeedbackRequest {
            if (overallRating == null || overallRating < 1 || overallRating > 5) {
                throw new IllegalArgumentException("Overall rating must be between 1 and 5");
            }
            if (contentRating != null && (contentRating < 1 || contentRating > 5)) {
                throw new IllegalArgumentException("Content rating must be between 1 and 5");
            }
            if (trainerRating != null && (trainerRating < 1 || trainerRating > 5)) {
                throw new IllegalArgumentException("Trainer rating must be between 1 and 5");
            }
            if (facilitiesRating != null && (facilitiesRating < 1 || facilitiesRating > 5)) {
                throw new IllegalArgumentException("Facilities rating must be between 1 and 5");
            }
            if (relevanceRating != null && (relevanceRating < 1 || relevanceRating > 5)) {
                throw new IllegalArgumentException("Relevance rating must be between 1 and 5");
            }
        }
    }
}
