package com.psu.training.program;

import com.psu.training.program.domain.Program;
import com.psu.training.program.domain.ProgramStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Program entity.
 * 
 * Package-private to enforce access through ProgramService only.
 * This ensures all business rules and state transitions are enforced.
 */
interface ProgramRepository extends JpaRepository<Program, Long> {

    /**
     * Find program by unique program code.
     */
    Optional<Program> findByProgramCode(String programCode);

    /**
     * Find all programs with a specific status.
     */
    List<Program> findByStatusOrderByScheduledDateDesc(ProgramStatus status);

    /**
     * Find programs scheduled within a date range.
     */
    @Query("SELECT p FROM Program p WHERE p.scheduledDate BETWEEN :startDate AND :endDate " +
            "ORDER BY p.scheduledDate")
    List<Program> findByScheduledDateBetween(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Find programs conducted within a date range.
     */
    @Query("SELECT p FROM Program p WHERE p.conductedDate BETWEEN :startDate AND :endDate " +
            "ORDER BY p.conductedDate DESC")
    List<Program> findByConductedDateBetween(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Find programs by category.
     */
    List<Program> findByCategoryOrderByScheduledDateDesc(String category);

    /**
     * Find programs created by a specific user.
     */
    List<Program> findByCreatedByOrderByCreatedAtDesc(String createdBy);

    /**
     * Check if a program code already exists.
     */
    boolean existsByProgramCode(String programCode);

    /**
     * Count programs by status.
     */
    long countByStatus(ProgramStatus status);
}
