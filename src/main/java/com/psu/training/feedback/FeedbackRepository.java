package com.psu.training.feedback;

import com.psu.training.feedback.domain.Feedback;
import com.psu.training.feedback.domain.FeedbackStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Feedback entity.
 */
@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    /**
     * Find all feedback for a program
     */
    List<Feedback> findByProgramId(Long programId);

    /**
     * Find feedback for specific employee
     */
    List<Feedback> findByEmployeeId(String employeeId);

    /**
     * Find feedback for employee in program
     */
    Optional<Feedback> findByProgramIdAndEmployeeId(Long programId, String employeeId);

    /**
     * Check if feedback exists
     */
    boolean existsByProgramIdAndEmployeeId(Long programId, String employeeId);

    /**
     * Find feedback by status
     */
    List<Feedback> findByProgramIdAndStatus(Long programId, FeedbackStatus status);

    /**
     * Count feedback by status
     */
    long countByProgramIdAndStatus(Long programId, FeedbackStatus status);

    /**
     * Count total feedback for program
     */
    long countByProgramId(Long programId);

    /**
     * Get average rating for program (only SUBMITTED feedback)
     */
    @Query("SELECT AVG(f.overallRating) FROM Feedback f WHERE f.programId = :programId AND f.status = 'SUBMITTED'")
    Double getAverageRatingByProgramId(@Param("programId") Long programId);
}
