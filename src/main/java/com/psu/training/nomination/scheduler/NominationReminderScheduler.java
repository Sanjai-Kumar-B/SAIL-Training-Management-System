package com.psu.training.nomination.scheduler;

import com.psu.training.nomination.DepartmentNominationRequestRepository;
import com.psu.training.nomination.NominationCampaignRepository;
import com.psu.training.nomination.domain.CampaignStatus;
import com.psu.training.nomination.domain.DepartmentNominationRequest;
import com.psu.training.nomination.domain.NominationCampaign;
import com.psu.training.nomination.domain.RequestStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class NominationReminderScheduler {

    private final NominationCampaignRepository campaignRepository;
    private final DepartmentNominationRequestRepository requestRepository;

    /**
     * Run daily at 9 AM.
     * Check for campaigns expiring in the next 2 days.
     */
    @Scheduled(cron = "0 0 9 * * ?")
    public void sendReminders() {
        log.info("Running Nomination Reminder Scheduler...");

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime twoDaysLater = now.plusDays(2);

        // Find campaigns that are SENT and expiring soon
        List<NominationCampaign> campaigns = campaignRepository.findByStatusAndDeadlineBetween(
                CampaignStatus.SENT, now, twoDaysLater);

        for (NominationCampaign campaign : campaigns) {
            log.info("Processing reminders for campaign ID: {} (Deadline: {})", campaign.getId(),
                    campaign.getDeadline());

            // Find pending requests
            List<DepartmentNominationRequest> pendingRequests = requestRepository.findByCampaignId(campaign.getId())
                    .stream()
                    .filter(req -> req.getStatus() == RequestStatus.PENDING)
                    .toList();

            for (DepartmentNominationRequest req : pendingRequests) {
                // In a real system, we would look up the Department Head's email and send a
                // notification.
                // Here we just log it.
                log.info("REMINDER: Department '{}' has pending nominations for Campaign {}. Deadline: {}",
                        req.getDepartment(), campaign.getId(), campaign.getDeadline());
            }
        }
    }
}
