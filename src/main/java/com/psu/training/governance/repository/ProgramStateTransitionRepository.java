package com.psu.training.governance.repository;

import com.psu.training.governance.domain.ProgramStateTransition;
import com.psu.training.governance.domain.ProgramStatus;
import com.psu.training.governance.domain.TransitionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for program state transition audit log.
 */
@Repository
public interface ProgramStateTransitionRepository extends JpaRepository<ProgramStateTransition, Long> {

    /**
     * Find all transitions for a program ordered by date.
     */
    @Query("SELECT t FROM ProgramStateTransition t WHERE t.programId = :programId ORDER BY t.transitionDate DESC")
    List<ProgramStateTransition> findByProgramIdOrderByTransitionDateDesc(@Param("programId") Long programId);

    /**
     * Find transitions by program and transition type.
     */
    List<ProgramStateTransition> findByProgramIdAndTransitionType(Long programId, TransitionType transitionType);

    /**
     * Find transitions in date range.
     */
    @Query("SELECT t FROM ProgramStateTransition t WHERE t.transitionDate BETWEEN :startDate AND :endDate ORDER BY t.transitionDate DESC")
    List<ProgramStateTransition> findByDateRange(@Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Find invalid transitions (for debugging).
     */
    List<ProgramStateTransition> findByIsValidTransition(Boolean isValid);

    /**
     * Count transitions for a program.
     */
    long countByProgramId(Long programId);

    /**
     * Find latest transition for a program.
     */
    @Query("SELECT t FROM ProgramStateTransition t WHERE t.programId = :programId ORDER BY t.transitionDate DESC LIMIT 1")
    ProgramStateTransition findLatestByProgramId(@Param("programId") Long programId);

    /**
     * Find transitions to a specific status.
     */
    List<ProgramStateTransition> findByToStatus(ProgramStatus toStatus);

    /**
     * Find transitions from a specific status.
     */
    List<ProgramStateTransition> findByFromStatus(ProgramStatus fromStatus);
}
