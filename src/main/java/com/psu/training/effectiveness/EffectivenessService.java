package com.psu.training.effectiveness;

import com.psu.training.common.exception.BusinessRuleException;
import com.psu.training.common.exception.NotFoundException;
import com.psu.training.effectiveness.domain.Effectiveness;
import com.psu.training.effectiveness.domain.EffectivenessStatus;
import com.psu.training.employee.EmployeeService;
import com.psu.training.employee.domain.Employee;
import com.psu.training.feedback.FeedbackService;
import com.psu.training.feedback.domain.Feedback;
import com.psu.training.feedback.domain.FeedbackStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service for Effectiveness Evaluation
 * 
 * CRITICAL BUSINESS RULE:
 * Effectiveness evaluation can ONLY be created if employee has SUBMITTED
 * feedback.
 * This enforces the training lifecycle: Attendance → Feedback → Effectiveness
 * 
 * Responsibilities:
 * - Create effectiveness evaluations (with feedback gating)
 * - Send effectiveness forms
 * - Submit effectiveness responses
 * - Retrieve effectiveness data
 * - Calculate statistics
 * - Find eligible employees
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EffectivenessService {

        private final EffectivenessRepository effectivenessRepository;
        private final FeedbackService feedbackService;
        private final EmployeeService employeeService;
        private final com.psu.training.governance.service.ProgramLifecycleService lifecycleService;

        /**
         * Create effectiveness evaluation
         * 
         * CRITICAL: Validates that feedback is SUBMITTED before allowing creation
         * 
         * @param request   Effectiveness creation request
         * @param createdBy User creating the effectiveness
         * @return Created effectiveness
         * @throws BusinessRuleException if feedback not submitted or duplicate exists
         */
        @Transactional
        public Effectiveness createEffectiveness(EffectivenessRequest request, String createdBy) {
                log.info("Creating effectiveness for program {} and employee {}",
                                request.programId(), request.employeeId());

                // CRITICAL: Validate feedback exists and is SUBMITTED
                validateFeedbackSubmitted(request.programId(), request.employeeId());

                // Check for duplicate
                if (effectivenessRepository.existsByProgramIdAndEmployeeId(
                                request.programId(), request.employeeId())) {
                        throw new BusinessRuleException(
                                        "Effectiveness evaluation already exists for employee " +
                                                        request.employeeId() + " in program " + request.programId());
                }

                // Fetch employee details for denormalization
                Employee employee = employeeService.findByEmployeeId(request.employeeId())
                                .orElseThrow(() -> new NotFoundException(
                                                "Employee not found: " + request.employeeId()));

                // Build effectiveness
                Effectiveness effectiveness = Effectiveness.builder()
                                .programId(request.programId())
                                .programCode(request.programCode())
                                .programTitle(request.programTitle())
                                .employeeId(request.employeeId())
                                .name(employee.getName())
                                .department(employee.getDepartment())
                                .designation(employee.getDesignation())
                                .status(EffectivenessStatus.PENDING)
                                .createdBy(createdBy)
                                .updatedBy(createdBy)
                                .build();

                Effectiveness saved = effectivenessRepository.save(effectiveness);

                // Update governance metrics
                EffectivenessStats stats = getStats(request.programId());
                lifecycleService.updateMetrics(request.programId(), null, null, null, (int) stats.total(), null,
                                stats.averageRating());

                log.info("Created effectiveness with ID: {}", saved.getId());
                return saved;
        }

        /**
         * Send effectiveness form to employee/supervisor
         * 
         * Transitions status from PENDING to SENT
         * Sets sentDate to current date (maps to legacy EFF_SEND)
         * 
         * @param id     Effectiveness ID
         * @param sentBy User sending the form
         * @return Updated effectiveness
         * @throws BusinessRuleException if status is not PENDING
         */
        @Transactional
        public Effectiveness sendEffectiveness(Long id, String sentBy) {
                log.info("Sending effectiveness form: {}", id);

                Effectiveness effectiveness = findById(id);

                if (effectiveness.getStatus() != EffectivenessStatus.PENDING) {
                        throw new BusinessRuleException(
                                        "Can only send PENDING effectiveness (current status: " +
                                                        effectiveness.getStatus() + ")");
                }

                effectiveness.setStatus(EffectivenessStatus.SENT);
                effectiveness.setSentDate(LocalDate.now());
                effectiveness.setUpdatedBy(sentBy);

                Effectiveness updated = effectivenessRepository.save(effectiveness);
                log.info("Sent effectiveness form: {}", id);

                return updated;
        }

        /**
         * Submit effectiveness response
         * 
         * Transitions status from SENT to RECEIVED
         * Sets receivedDate to current date (maps to legacy EFF_RCVD)
         * Updates all rating and feedback fields
         * 
         * @param id          Effectiveness ID
         * @param response    Effectiveness response data
         * @param submittedBy User submitting the response
         * @return Updated effectiveness
         * @throws BusinessRuleException if status is not SENT or overall rating missing
         */
        @Transactional
        public Effectiveness submitResponse(Long id, EffectivenessResponse response, String submittedBy) {
                log.info("Submitting effectiveness response: {}", id);

                Effectiveness effectiveness = findById(id);

                if (effectiveness.getStatus() != EffectivenessStatus.SENT) {
                        throw new BusinessRuleException(
                                        "Can only submit response for SENT effectiveness (current status: " +
                                                        effectiveness.getStatus() + ")");
                }

                // Validate overall rating is provided
                if (response.overallRating() == null || response.overallRating() < 1 || response.overallRating() > 5) {
                        throw new BusinessRuleException(
                                        "Overall rating (1-5) is required when submitting effectiveness response");
                }

                // Update effectiveness with response data
                effectiveness.setStatus(EffectivenessStatus.RECEIVED);
                effectiveness.setReceivedDate(LocalDate.now());
                effectiveness.setApplicationRating(response.applicationRating());
                effectiveness.setRetentionRating(response.retentionRating());
                effectiveness.setPerformanceRating(response.performanceRating());
                effectiveness.setBehavioralRating(response.behavioralRating());
                effectiveness.setOverallRating(response.overallRating());
                effectiveness.setSkillsApplied(response.skillsApplied());
                effectiveness.setPerformanceImpact(response.performanceImpact());
                effectiveness.setChallenges(response.challenges());
                effectiveness.setRecommendations(response.recommendations());
                effectiveness.setSupervisorComments(response.supervisorComments());
                effectiveness.setEvaluatorNumber(response.evaluatorNumber());
                effectiveness.setEvaluatorName(response.evaluatorName());
                effectiveness.setEvaluatorType(response.evaluatorType());
                effectiveness.setUpdatedBy(submittedBy);

                Effectiveness updated = effectivenessRepository.save(effectiveness);

                // Update governance metrics
                EffectivenessStats stats = getStats(updated.getProgramId());
                lifecycleService.updateMetrics(updated.getProgramId(), null, null, null, (int) stats.total(), null,
                                stats.averageRating());

                log.info("Submitted effectiveness response: {}", id);
                return updated;
        }

        /**
         * Get all effectiveness evaluations for a program
         */
        public List<Effectiveness> getByProgram(Long programId) {
                return effectivenessRepository.findByProgramId(programId);
        }

        /**
         * Get all effectiveness evaluations by an employee
         */
        public List<Effectiveness> getByEmployee(String employeeId) {
                return effectivenessRepository.findByEmployeeId(employeeId);
        }

        /**
         * Get effectiveness statistics for a program
         */
        public EffectivenessStats getStats(Long programId) {
                long total = effectivenessRepository.countByProgramId(programId);
                long pending = effectivenessRepository.countByProgramIdAndStatus(
                                programId, EffectivenessStatus.PENDING);
                long sent = effectivenessRepository.countByProgramIdAndStatus(
                                programId, EffectivenessStatus.SENT);
                long received = effectivenessRepository.countByProgramIdAndStatus(
                                programId, EffectivenessStatus.RECEIVED);
                long reviewed = effectivenessRepository.countByProgramIdAndStatus(
                                programId, EffectivenessStatus.REVIEWED);
                Double avgRating = effectivenessRepository.getAverageRatingByProgramId(programId);

                return new EffectivenessStats(
                                total,
                                pending,
                                sent,
                                received,
                                reviewed,
                                avgRating != null ? avgRating : 0.0);
        }

        /**
         * Get eligible employees for effectiveness evaluation
         * 
         * Returns employees who have:
         * 1. SUBMITTED feedback for the program
         * 2. Do NOT have an effectiveness record yet
         */
        public List<EligibleEmployee> getEligibleEmployees(Long programId) {
                List<Object[]> results = effectivenessRepository.findEligibleEmployees(programId);

                return results.stream()
                                .map(row -> new EligibleEmployee(
                                                (String) row[0], // employeeId
                                                (String) row[1], // name
                                                (String) row[2] // department
                                ))
                                .collect(Collectors.toList());
        }

        /**
         * CRITICAL: Validate that feedback is SUBMITTED
         * 
         * This is the core business rule that gates effectiveness evaluation.
         * Ensures training lifecycle: Attendance → Feedback → Effectiveness
         * 
         * @param programId      Program ID
         * @param employeeNumber Employee number
         * @throws BusinessRuleException if feedback not found or not SUBMITTED
         */
        private void validateFeedbackSubmitted(Long programId, String employeeId) {
                Optional<Feedback> feedbackOpt = feedbackService.getFeedbackByProgramAndEmployee(
                                programId, employeeId);

                if (feedbackOpt.isEmpty()) {
                        throw new BusinessRuleException(
                                        "Cannot create effectiveness: No feedback found for employee " +
                                                        employeeId + " in program " + programId + ". " +
                                                        "Employee must submit feedback before effectiveness evaluation.");
                }

                Feedback feedback = feedbackOpt.get();
                if (feedback.getStatus() != FeedbackStatus.SUBMITTED) {
                        throw new BusinessRuleException(
                                        "Cannot create effectiveness: Feedback must be SUBMITTED " +
                                                        "(current status: " + feedback.getStatus() + "). " +
                                                        "Employee must complete feedback submission first.");
                }
        }

        /**
         * Find effectiveness by ID
         * 
         * @param id Effectiveness ID
         * @return Effectiveness
         * @throws ResourceNotFoundException if not found
         */
        private Effectiveness findById(Long id) {
                return effectivenessRepository.findById(id)
                                .orElseThrow(() -> new NotFoundException(
                                                "Effectiveness not found: " + id));
        }

        // ========== DTOs ==========

        /**
         * Request to create effectiveness evaluation
         */
        public record EffectivenessRequest(
                        Long programId,
                        String programCode,
                        String programTitle,
                        String employeeId) {
        }

        /**
         * Response data for effectiveness evaluation
         */
        public record EffectivenessResponse(
                        Integer applicationRating, // 1-5
                        Integer retentionRating, // 1-5
                        Integer performanceRating, // 1-5
                        Integer behavioralRating, // 1-5
                        Integer overallRating, // 1-5 (required)
                        String skillsApplied,
                        String performanceImpact,
                        String challenges,
                        String recommendations,
                        String supervisorComments,
                        String evaluatorNumber,
                        String evaluatorName,
                        String evaluatorType // SELF, SUPERVISOR, PEER
        ) {
        }

        /**
         * Statistics for effectiveness evaluations
         */
        public record EffectivenessStats(
                        long total,
                        long pending,
                        long sent,
                        long received,
                        long reviewed,
                        double averageRating) {
        }

        /**
         * Eligible employee for effectiveness evaluation
         */
        public record EligibleEmployee(
                        String employeeId,
                        String name,
                        String department) {
        }
}
