package com.psu.training.nomination;

import com.psu.training.nomination.domain.CampaignStatus;
import com.psu.training.nomination.domain.NominationCampaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NominationCampaignRepository extends JpaRepository<NominationCampaign, Long> {
    Optional<NominationCampaign> findByProgramId(Long programId);

    List<NominationCampaign> findByStatus(CampaignStatus status);

    // Find campaigns that are SENT and deadline is between now and X date
    List<NominationCampaign> findByStatusAndDeadlineBetween(CampaignStatus status, java.time.LocalDateTime start,
            java.time.LocalDateTime end);
}
