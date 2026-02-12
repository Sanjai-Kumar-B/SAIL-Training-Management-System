package com.psu.training.nomination;

import com.psu.training.nomination.domain.Nomination;
import com.psu.training.nomination.domain.NominationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Nomination entity.
 */
@Repository
public interface NominationRepository extends JpaRepository<Nomination, Long> {

    /**
     * Find all nominations for a program
     */
    List<Nomination> findByProgramId(Long programId);

    /**
     * Find all nominations for a schedule
     */
    List<Nomination> findByScheduleId(Long scheduleId);

    /**
     * Find nominations for specific employee
     */
    List<Nomination> findByEmployeeId(String employeeId);

    /**
     * Find nomination for employee in schedule
     */
    Optional<Nomination> findByScheduleIdAndEmployeeId(Long scheduleId, String employeeId);

    /**
     * Check if nomination exists
     */
    boolean existsByScheduleIdAndEmployeeId(Long scheduleId, String employeeId);

    /**
     * Find nominations by status
     */
    List<Nomination> findByScheduleIdAndStatus(Long scheduleId, NominationStatus status);

    /**
     * Count nominations by status
     */
    long countByScheduleIdAndStatus(Long scheduleId, NominationStatus status);

    /**
     * Count total nominations for schedule
     */
    long countByScheduleId(Long scheduleId);
}
