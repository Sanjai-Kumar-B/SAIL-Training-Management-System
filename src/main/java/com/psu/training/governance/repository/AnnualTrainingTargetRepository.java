package com.psu.training.governance.repository;

import com.psu.training.governance.domain.AnnualTrainingTarget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for annual training targets.
 */
@Repository
public interface AnnualTrainingTargetRepository extends JpaRepository<AnnualTrainingTarget, Long> {

    /**
     * Find target by year.
     */
    Optional<AnnualTrainingTarget> findByTargetYear(Integer targetYear);

    /**
     * Check if target exists for year.
     */
    boolean existsByTargetYear(Integer targetYear);

    /**
     * Find all targets ordered by year descending.
     */
    @Query("SELECT t FROM AnnualTrainingTarget t ORDER BY t.targetYear DESC")
    List<AnnualTrainingTarget> findAllOrderByYearDesc();

    /**
     * Find targets within year range.
     */
    @Query("SELECT t FROM AnnualTrainingTarget t WHERE t.targetYear BETWEEN :startYear AND :endYear ORDER BY t.targetYear")
    List<AnnualTrainingTarget> findByYearRange(@Param("startYear") Integer startYear,
            @Param("endYear") Integer endYear);
}
