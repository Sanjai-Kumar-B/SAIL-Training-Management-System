package com.psu.training.nomination;

import com.psu.training.common.exception.BusinessRuleException;
import com.psu.training.common.exception.NotFoundException;
import com.psu.training.employee.domain.Employee;
import com.psu.training.employee.EmployeeService;
import com.psu.training.nomination.domain.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for department heads to manage their nominations.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class DepartmentNominationService {

    private final DepartmentNominationRequestRepository requestRepository;
    private final DepartmentNomineeRepository nomineeRepository;
    private final EmployeeService employeeService;
    private final NominationCampaignRepository campaignRepository;

    /**
     * Get pending requests for a specific department.
     */
    @Transactional(readOnly = true)
    public List<DepartmentNominationRequest> getRequestsByDepartment(String department) {
        return requestRepository.findByDepartmentAndStatus(department, RequestStatus.PENDING);
    }

    /**
     * Get all requests for a specific department (history).
     */
    @Transactional(readOnly = true)
    public List<DepartmentNominationRequest> getAllRequestsByDepartment(String department) {
        // This method can be expanded with pagination if needed
        // For now, implementing simple find by department is enough but custom query
        // needed ideally
        // using example matcher or custom repo method.
        // Re-using exiting repo method structure for now if exists or adding logic in
        // controller/repo
        // Actually repo has findByCampaignIdAndDepartment, let's stick to
        // getRequestsByDepartment for strict use
        // or add a findByDepartment in repo.
        // For strictness, let's implement validation logic here.
        return requestRepository.findAll().stream()
                .filter(r -> r.getDepartment().equals(department))
                .toList();
    }

    /**
     * Get nominees for a specific request.
     */
    @Transactional(readOnly = true)
    public List<DepartmentNominee> getNominees(Long requestId) {
        return nomineeRepository.findByRequestId(requestId);
    }

    /**
     * Get a specific request.
     */
    @Transactional(readOnly = true)
    public DepartmentNominationRequest getRequest(Long requestId) {
        return requestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Request not found: " + requestId));
    }

    /**
     * Add a nominee to a request.
     */
    public DepartmentNominee addNominee(Long requestId, String employeeId, String requesterId) {
        log.info("Adding nominee {} to request {} by {}", employeeId, requestId, requesterId);

        DepartmentNominationRequest request = getRequest(requestId);

        // Validate Requester Department
        Employee requester = employeeService.findByEmployeeId(requesterId)
                .orElseThrow(() -> new NotFoundException("Requester not found: " + requesterId));

        if (!requester.getDepartment().equals(request.getDepartment())) {
            throw new BusinessRuleException("You are not authorized to manage nominations for this department");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BusinessRuleException("Cannot add nominees to non-pending request");
        }

        // Validate Campaign Deadline
        NominationCampaign campaign = campaignRepository.findById(request.getCampaignId())
                .orElseThrow(() -> new NotFoundException("Campaign not found"));

        if (LocalDateTime.now().isAfter(campaign.getDeadline())) {
            throw new BusinessRuleException("Campaign deadline has passed");
        }

        // Validate Employee belongs to Department
        Employee employee = employeeService.findByEmployeeId(employeeId)
                .orElseThrow(() -> new NotFoundException("Employee not found: " + employeeId));

        if (!employee.getDepartment().equalsIgnoreCase(request.getDepartment())) {
            throw new BusinessRuleException("Employee does not belong to the requesting department");
        }

        // Check for duplicates in this request
        boolean exists = nomineeRepository.findByRequestId(requestId).stream()
                .anyMatch(n -> n.getEmployeeId().equals(employeeId));

        if (exists) {
            throw new BusinessRuleException("Employee already nominated in this request");
        }

        DepartmentNominee nominee = DepartmentNominee.builder()
                .requestId(requestId)
                .employeeId(employeeId)
                .status(NomineeStatus.DRAFT)
                .build();

        return nomineeRepository.save(nominee);
    }

    /**
     * Remove a nominee from a request.
     */
    public void removeNominee(Long nomineeId) {
        log.info("Removing nominee {}", nomineeId);

        DepartmentNominee nominee = nomineeRepository.findById(nomineeId)
                .orElseThrow(() -> new NotFoundException("Nominee not found: " + nomineeId));

        DepartmentNominationRequest request = getRequest(nominee.getRequestId());
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BusinessRuleException("Cannot remove nominees from non-pending request");
        }

        nomineeRepository.delete(nominee);
    }

    /**
     * Submit nomination request.
     */
    public DepartmentNominationRequest submitNomination(Long requestId, String submittedBy) {
        log.info("Submitting nomination request {}", requestId);

        DepartmentNominationRequest request = getRequest(requestId);

        // Validate Requester Department
        Employee requester = employeeService.findByEmployeeId(submittedBy)
                .orElseThrow(() -> new NotFoundException("Requester not found: " + submittedBy));

        if (!requester.getDepartment().equals(request.getDepartment())) {
            throw new BusinessRuleException("You are not authorized to submit nominations for this department");
        }

        if (request.getStatus() != RequestStatus.PENDING && request.getStatus() != RequestStatus.REJECTED) {
            // Allow re-submission if rejected? Logic says PENDING.
            // If REJECTED, maybe it should be reopened to PENDING first.
            // For now strict check.
            throw new BusinessRuleException("Request is not in PENDING state");
        }

        List<DepartmentNominee> nominees = nomineeRepository.findByRequestId(requestId);
        if (nominees.isEmpty()) {
            throw new BusinessRuleException("Cannot submit empty nomination request");
        }

        // Validate Campaign Deadline again
        NominationCampaign campaign = campaignRepository.findById(request.getCampaignId())
                .orElseThrow(() -> new NotFoundException("Campaign not found"));

        if (LocalDateTime.now().isAfter(campaign.getDeadline()) && request.getStatus() != RequestStatus.REJECTED) {
            // Maybe allow late submission if explicitly handled, but strictly enforcing
            // deadline as per requirements.
            throw new BusinessRuleException("Campaign deadline has passed");
        }

        // Finalize nominees
        nominees.forEach(n -> {
            n.setStatus(NomineeStatus.FINALIZED);
            nomineeRepository.save(n);
        });

        request.setStatus(RequestStatus.SUBMITTED);
        request.setSubmittedAt(LocalDateTime.now());
        request.setSubmittedBy(submittedBy);

        return requestRepository.save(request);
    }
}
