package com.psu.training.governance.service;

import com.psu.training.attendance.AttendanceRepository;
import com.psu.training.attendance.domain.AttendanceStatus;
import com.psu.training.governance.domain.AnnualTrainingTarget;
import com.psu.training.governance.domain.MonthlySchedule;
import com.psu.training.governance.domain.ProgramLifecycle;
import com.psu.training.governance.domain.ProgramStatus;
import com.psu.training.governance.dto.AnnualTargetMetrics;
import com.psu.training.governance.dto.MonthlyAdherenceMetrics;
import com.psu.training.governance.dto.ProgramCompletionMetrics;
import com.psu.training.governance.repository.ProgramLifecycleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service for calculating governance metrics.
 * 
 * Responsibilities:
 * - Calculate annual target achievement
 * - Calculate monthly schedule adherence
 * - Calculate program completion metrics
 * - Provide dashboard data
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GovernanceMetricsService {

    private final AnnualTargetService targetService;
    private final MonthlyScheduleService scheduleService;
    private final ProgramLifecycleRepository lifecycleRepository;
    private final AttendanceRepository attendanceRepository;

    /**
     * Calculate annual target achievement metrics.
     * 
     * @param year Year
     * @return Annual metrics
     */
    public AnnualTargetMetrics calculateAnnualMetrics(Integer year) {
        log.debug("Calculating annual metrics for year {}", year);

        // Get target
        AnnualTrainingTarget target = targetService.getTargetByYear(year);

        // Calculate actual counts from program lifecycle
        Set<ProgramStatus> completedStatuses = Set.of(
                ProgramStatus.COMPLETED,
                ProgramStatus.ATTENDANCE_PENDING,
                ProgramStatus.ATTENDANCE_RECORDED,
                ProgramStatus.FEEDBACK_PENDING,
                ProgramStatus.FEEDBACK_RECORDED,
                ProgramStatus.EFFECTIVENESS_PENDING,
                ProgramStatus.EFFECTIVENESS_RECORDED,
                ProgramStatus.CLOSED);

        long actualEvents = lifecycleRepository.countByYearAndStatusIn(year, completedStatuses);

        // Compute LIVE participants from Attendance records
        List<ProgramLifecycle> completedPrograms = lifecycleRepository.findByYearAndStatusIn(year, completedStatuses);
        List<Long> programIds = completedPrograms.stream().map(ProgramLifecycle::getProgramId)
                .collect(Collectors.toList());

        long actualParticipants = 0;
        if (!programIds.isEmpty()) {
            actualParticipants = attendanceRepository.countDistinctByProgramIdInAndStatus(programIds,
                    AttendanceStatus.PRESENT);
        }

        long actualHours = lifecycleRepository.sumTrainingHoursByYear(year);

        // Calculate achievement percentages
        double eventAchievement = (actualEvents * 100.0) / target.getTargetEvents();
        double participantAchievement = (actualParticipants * 100.0) / target.getTargetParticipants();

        Double hoursAchievement = null;
        if (target.getTargetTrainingHours() != null && target.getTargetTrainingHours() > 0) {
            hoursAchievement = (actualHours * 100.0) / target.getTargetTrainingHours();
        }

        // Determine status
        String status;
        double avgAchievement = (eventAchievement + participantAchievement) / 2;
        if (avgAchievement >= 100) {
            status = "EXCEEDED";
        } else if (avgAchievement >= 80) {
            status = "ON_TRACK";
        } else {
            status = "AT_RISK";
        }

        return AnnualTargetMetrics.builder()
                .year(year)
                .targetEvents(target.getTargetEvents())
                .actualEvents((int) actualEvents)
                .eventAchievementPercentage(eventAchievement)
                .targetParticipants(target.getTargetParticipants())
                .actualParticipants((int) actualParticipants)
                .participantAchievementPercentage(participantAchievement)
                .targetTrainingHours(target.getTargetTrainingHours())
                .actualTrainingHours((int) actualHours)
                .hoursAchievementPercentage(hoursAchievement)
                .status(status)
                .build();
    }

    /**
     * Calculate monthly schedule adherence metrics.
     * 
     * @param year  Year
     * @param month Month (1-12)
     * @return Monthly adherence metrics
     */
    public MonthlyAdherenceMetrics calculateMonthlyAdherence(Integer year, Integer month) {
        log.debug("Calculating monthly adherence for {}-{}", year, month);

        // Get schedule
        MonthlySchedule schedule = scheduleService.getScheduleByYearMonth(year, month);

        // Get counts from program lifecycle
        long onSchedule = lifecycleRepository.countByYearMonthAndOnSchedule(year, month, true);
        long rescheduled = lifecycleRepository.countByYearMonthAndRescheduled(year, month, true);
        long cancelled = lifecycleRepository.countByYearMonthAndCancelled(year, month, true);

        // Calculate adherence percentage
        double adherence = 0.0;
        if (schedule.getPlannedProgramsCount() > 0) {
            adherence = (onSchedule * 100.0) / schedule.getPlannedProgramsCount();
        }

        // Calculate completion rate
        double completionRate = 0.0;
        if (schedule.getPlannedProgramsCount() > 0) {
            completionRate = (schedule.getActualProgramsCount() * 100.0) / schedule.getPlannedProgramsCount();
        }

        // Determine status
        String status;
        if (adherence >= 90) {
            status = "GOOD";
        } else if (adherence >= 70) {
            status = "WARNING";
        } else {
            status = "CRITICAL";
        }

        return MonthlyAdherenceMetrics.builder()
                .year(year)
                .month(month)
                .plannedPrograms(schedule.getPlannedProgramsCount())
                .onSchedulePrograms((int) onSchedule)
                .rescheduledPrograms((int) rescheduled)
                .cancelledPrograms((int) cancelled)
                .actualPrograms(schedule.getActualProgramsCount())
                .adherencePercentage(adherence)
                .completionRate(completionRate)
                .status(status)
                .build();
    }

    /**
     * Calculate program completion metrics.
     * 
     * @param programId Program ID
     * @return Program completion metrics
     */
    public ProgramCompletionMetrics calculateProgramCompletionMetrics(Long programId) {
        log.debug("Calculating completion metrics for program {}", programId);

        ProgramLifecycle lifecycle = lifecycleRepository.findByProgramId(programId)
                .orElseThrow(() -> new IllegalArgumentException("Lifecycle not found for program " + programId));

        // Calculate completion percentage based on lifecycle stage
        double completionPercentage = calculateCompletionPercentage(lifecycle.getCurrentStatus());

        return ProgramCompletionMetrics.builder()
                .programId(programId)
                .currentStatus(lifecycle.getCurrentStatus())
                .plannedParticipants(lifecycle.getPlannedParticipants())
                .actualParticipants(lifecycle.getActualParticipants())
                .nominationCount(lifecycle.getNominationCount())
                .attendanceCount(lifecycle.getAttendanceCount())
                .attendancePercentage(lifecycle.getAttendancePercentage())
                .feedbackCount(lifecycle.getFeedbackCount())
                .feedbackResponseRate(lifecycle.getFeedbackResponseRate())
                .averageFeedbackRating(lifecycle.getAverageFeedbackRating())
                .effectivenessCount(lifecycle.getEffectivenessCount())
                .isOnSchedule(lifecycle.getIsOnSchedule())
                .isRescheduled(lifecycle.getIsRescheduled())
                .rescheduledCount(lifecycle.getRescheduledCount())
                .completionPercentage(completionPercentage)
                .build();
    }

    /**
     * Calculate completion percentage based on status.
     */
    private double calculateCompletionPercentage(ProgramStatus status) {
        return switch (status) {
            case DRAFT -> 0.0;
            case SCHEDULED -> 10.0;
            case NOMINATION_OPEN -> 20.0;
            case NOMINATION_CLOSED -> 30.0;
            case READY_TO_START -> 40.0;
            case IN_PROGRESS -> 50.0;
            case COMPLETED, ATTENDANCE_PENDING -> 60.0;
            case ATTENDANCE_RECORDED, FEEDBACK_PENDING -> 70.0;
            case FEEDBACK_RECORDED, EFFECTIVENESS_PENDING -> 80.0;
            case EFFECTIVENESS_RECORDED -> 90.0;
            case CLOSED -> 100.0;
            case CANCELLED -> 0.0;
            case RESCHEDULED -> 0.0;
        };
    }
}
