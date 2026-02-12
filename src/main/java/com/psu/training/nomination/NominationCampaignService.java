package com.psu.training.nomination;

import com.psu.training.common.exception.BusinessRuleException;
import com.psu.training.common.exception.NotFoundException;
import com.psu.training.employee.EmployeeService;
import com.psu.training.nomination.domain.*;
import com.psu.training.program.domain.Program;
import com.psu.training.program.ProgramService;
import com.psu.training.program.domain.ProgramStatus; // Import ProgramStatus
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for managing nomination campaigns.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class NominationCampaignService {

    private final NominationCampaignRepository campaignRepository;
    private final DepartmentNominationRequestRepository requestRepository;
    private final ProgramService programService;
    private final EmployeeService employeeService;

    /**
     * Create a new campaign for a program.
     */
    public NominationCampaign createCampaign(Long programId, LocalDateTime deadline, String createdBy) {
        log.info("Creating nomination campaign for program {}", programId);

        Program program = programService.findProgramById(programId);

        // Use full enum reference if needed, or import. Using simple name if imported.
        if (program.getStatus() == ProgramStatus.CLOSED || program.getStatus() == ProgramStatus.CONDUCTED) {
            throw new BusinessRuleException("Cannot create campaign for closed or conducted programs");
        }

        if (campaignRepository.findByProgramId(programId).isPresent()) {
            throw new BusinessRuleException("Campaign already exists for this program");
        }

        NominationCampaign campaign = NominationCampaign.builder()
                .programId(programId)
                .deadline(deadline)
                .status(CampaignStatus.DRAFT)
                .createdBy(createdBy)
                .build();

        return campaignRepository.save(campaign);
    }

    /**
     * Send campaign to all departments.
     * Creates a DepartmentNominationRequest for each distinct department.
     */
    public void sendCampaign(Long campaignId, String sentBy) {
        log.info("Sending campaign {}", campaignId);

        NominationCampaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new NotFoundException("Campaign not found: " + campaignId));

        if (campaign.getStatus() != CampaignStatus.DRAFT) {
            throw new BusinessRuleException("Only DRAFT campaigns can be sent");
        }

        // Fetch all distinct departments
        List<String> departments = employeeService.getAllDepartments();

        if (departments.isEmpty()) {
            log.warn("No departments found to send campaign to.");
        }

        for (String dept : departments) {
            // Check if request already exists (re-run safety)
            if (requestRepository.findByCampaignIdAndDepartment(campaignId, dept).isEmpty()) {
                DepartmentNominationRequest request = DepartmentNominationRequest.builder()
                        .campaignId(campaignId)
                        .department(dept)
                        .status(RequestStatus.PENDING)
                        .build();
                requestRepository.save(request);
            }
        }

        campaign.setStatus(CampaignStatus.SENT);
        campaign.setUpdatedBy(sentBy);
        campaignRepository.save(campaign);
    }

    /**
     * Close a campaign manually or by scheduler.
     */
    public void closeCampaign(Long campaignId, String closedBy) {
        log.info("Closing campaign {}", campaignId);

        NominationCampaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new NotFoundException("Campaign not found: " + campaignId));

        campaign.setStatus(CampaignStatus.CLOSED);
        campaign.setUpdatedBy(closedBy);
        campaignRepository.save(campaign);
    }

    @Transactional(readOnly = true)
    public NominationCampaign getCampaign(Long campaignId) {
        return campaignRepository.findById(campaignId)
                .orElseThrow(() -> new NotFoundException("Campaign not found: " + campaignId));
    }

    @Transactional(readOnly = true)
    public NominationCampaign getCampaignByProgram(Long programId) {
        return campaignRepository.findByProgramId(programId)
                .orElseThrow(() -> new NotFoundException("Campaign not found for program: " + programId));
    }
}
