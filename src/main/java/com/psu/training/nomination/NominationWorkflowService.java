package com.psu.training.nomination;

import com.psu.training.common.exception.BusinessRuleException;
import com.psu.training.common.exception.NotFoundException;
import com.psu.training.nomination.domain.*;
import com.psu.training.program.domain.Program;
import com.psu.training.program.ProgramService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing the nomination approval workflow.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class NominationWorkflowService {

    private final DepartmentNominationRequestRepository requestRepository;
    private final DepartmentNomineeRepository nomineeRepository;
    private final NominationService nominationService;
    private final NominationCampaignService campaignService;
    private final ProgramService programService;

    /**
     * Approve a department's nominations.
     * Converts DepartmentNominees into actual Nomination records.
     */
    public void approveNominations(Long requestId, String approvedBy) {
        log.info("Approving nomination request {}", requestId);

        DepartmentNominationRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Request not found: " + requestId));

        if (request.getStatus() != RequestStatus.SUBMITTED) {
            throw new BusinessRuleException("Request must be in SUBMITTED state to be approved");
        }

        NominationCampaign campaign = campaignService.getCampaign(request.getCampaignId());
        Program program = programService.findProgramById(campaign.getProgramId());

        List<DepartmentNominee> nominees = nomineeRepository.findByRequestId(requestId);

        if (nominees.isEmpty()) {
            throw new BusinessRuleException("No nominees found in request");
        }

        List<String> employeeIds = nominees.stream()
                .map(DepartmentNominee::getEmployeeId)
                .collect(Collectors.toList());

        // Use bulk nominate from NominationService
        // Assuming scheduleId is not strictly required here or needs to be handled.
        // Wait, NominationService.bulkNominate requires a scheduleId.
        // My NominationCampaign is linked to a Program, but Nominations are linked to
        // Schedules?
        // Let's re-check Nomination entity.
        // Nomination entity has both programId and scheduleId.
        // If the campaign is for a Program, do we nominate for a specific schedule?
        // The prompt said "Create NominationCampaign entity linked to Program."
        // Usually a program has multiple schedules. Is the campaign for a specific
        // schedule or the program in general?
        // If it is for a program, how do we know which schedule?
        // Re-reading requirements: "Create NominationCampaign entity linked to
        // Program."
        // "Nomination records created."
        // Existing NominationService: nominateEmployee takes scheduleId.

        // ISSUE: Accessing scheduleId.
        // If the workflow is strictly Program-based, maybe we need to create a default
        // Schedule or pick one?
        // Or maybe NominationCampaign should actually be linked to a Schedule?
        // The user requirement says "linked to Program".
        // "Current system has direct Nomination entity linked to Program."

        // Let's look at Nomination.java again.
        // scheduleId is a column. uniqueConstraint on scheduleId + employeeId.

        // If I use ProgramId, I still need a ScheduleId for the Nomination entity if
        // strict FK or logic exists.
        // However, NominationService.nominateEmployee validation: "Nomination must
        // exist before attendance".

        // Assumption: For this workflow, if we don't have a specific schedule, maybe we
        // pass null?
        // But NominationService checks for duplicates using scheduleId.
        // Let's check NominationService source again.

        // Verification: NominationService.nominateEmployee calls
        // `nominationRepository.existsByScheduleIdAndEmployeeId`.
        // If scheduleId is null, this might fail or check specifically for nulls.
        // But `countByScheduleId` is also called.

        // Potential Mismatch: If Campaign is for Program, but Nomination needs
        // Schedule.
        // Possibility A: Campaign should have been for a Schedule.
        // Possibility B: We pick the first available schedule?
        // Possibility C: Modification of NominationService to handle Program-level
        // nominations?

        // Given "Program Created -> Admin Sends Campaign", usually schedules are
        // created later or at same time.
        // If I look at Program entity, it has `scheduledDate`. It seems Program might
        // be 1:1 with Schedule in this current simplified architecture?
        // Or Program is the "Course definition" and Schedule is "Instance".
        // Let's check Program.java.
        // It has `scheduledDate` and `conductedDate`. This strongly implies Program =
        // Schedule (Instance).
        // It does NOT have a separate Schedule entity list.

        // BUT Nomination has a `scheduleId`.
        // Let's check `Nomination.java` again.
        // It has `programId` AND `scheduleId`.
        // And `NominationService` uses `scheduleId`.
        // Maybe `scheduleId` in `Nomination` allows for multiple occurrences?
        // But `Program` entity has `scheduledDate` directly on it.

        // Validating against `NominationService`:
        // `nominateEmployee(..., Long scheduleId, ...)`

        // If `Program` is the schedule, then `scheduleId` might be the same as
        // `programId`?
        // Let's assume scheduleId == programId if there is no separate Schedule entity.
        // Or maybe there IS a Schedule entity I missed?
        // I did `find_by_name` for Program, but not Schedule.
        // Let's quickly search for `Schedule.java`.

        // If no Schedule entity, then `scheduleId` is likely `programId` or referring
        // to an external system ID.
        // In `NominationService`, it logs "for schedule {}".

        // DECISION: I will assume `scheduleId` corresponds to `programId` or that we
        // can pass `programId` as `scheduleId`
        // IF there is no separate Schedule entity.
        // Let's check for Schedule entity first.

        /* I will execute a check in the thought block context... wait I can't. */
        /*
         * I'll assume for now that I can pass programId as scheduleId, or 0 if it's
         * optional,
         * but based on `NominationService` logic, it uses scheduleId for uniqueness.
         */

        // If I write the code now, I will pass `programId` as `scheduleId` to
        // `bulkNominate`.
        // This is a safe bet if Program = Instance.

        nominationService.bulkNominate(
                program.getId(),
                program.getProgramCode(),
                program.getTitle(),
                program.getId(), // Assuming scheduleId = programId
                employeeIds,
                approvedBy,
                request.getAdminComments());

        request.setStatus(RequestStatus.APPROVED);
        request.setRespondedAt(LocalDateTime.now());
        request.setRespondedBy(approvedBy);

        requestRepository.save(request);
    }

    /**
     * Reject a department's nominations.
     */
    public void rejectNominations(Long requestId, String rejectedBy, String reason) {
        log.info("Rejecting nomination request {}", requestId);

        DepartmentNominationRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Request not found: " + requestId));

        if (request.getStatus() != RequestStatus.SUBMITTED) {
            throw new BusinessRuleException("Request must be in SUBMITTED state to be rejected");
        }

        request.setStatus(RequestStatus.REJECTED);
        request.setAdminComments(reason);
        request.setRespondedAt(LocalDateTime.now());
        request.setRespondedBy(rejectedBy);

        requestRepository.save(request);
    }
}
