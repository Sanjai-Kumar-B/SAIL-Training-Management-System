package com.psu.training.nomination.api;

import com.psu.training.nomination.NominationCampaignService;
import com.psu.training.nomination.domain.NominationCampaign;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/nomination-campaigns")
@RequiredArgsConstructor
public class NominationCampaignController {

    private final NominationCampaignService campaignService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<NominationCampaign> createCampaign(
            @RequestParam Long programId,
            @RequestParam String deadline) { // Expecting ISO8601 string or handled by binder

        // Simple conversion for now, or use @DateTimeFormat
        LocalDateTime deadlineDt = LocalDateTime.parse(deadline);
        Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication();
        String createdBy = auth.getName();

        return ResponseEntity.ok(campaignService.createCampaign(programId, deadlineDt, createdBy));
    }

    @PostMapping("/{id}/send")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> sendCampaign(@PathVariable Long id) {
        Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication();
        String sentBy = auth.getName();
        campaignService.sendCampaign(id, sentBy);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> closeCampaign(@PathVariable Long id) {
        Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication();
        String closedBy = auth.getName();
        campaignService.closeCampaign(id, closedBy);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('DEPARTMENT_HEAD')")
    public ResponseEntity<NominationCampaign> getCampaign(@PathVariable Long id) {
        return ResponseEntity.ok(campaignService.getCampaign(id));
    }

    @GetMapping("/program/{programId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('DEPARTMENT_HEAD')")
    public ResponseEntity<NominationCampaign> getCampaignByProgram(@PathVariable Long programId) {
        return ResponseEntity.ok(campaignService.getCampaignByProgram(programId));
    }
}
