package com.psu.training.nomination.api;

import com.psu.training.common.exception.BusinessRuleException;
import com.psu.training.employee.EmployeeService;
import com.psu.training.employee.domain.Employee;
import com.psu.training.nomination.DepartmentNominationService;
import com.psu.training.nomination.NominationWorkflowService;
import com.psu.training.nomination.domain.DepartmentNominationRequest;
import com.psu.training.nomination.domain.DepartmentNominee;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/department-nominations")
@RequiredArgsConstructor
public class DepartmentNominationController {

    private final DepartmentNominationService service;
    private final NominationWorkflowService workflowService;
    private final EmployeeService employeeService;

    @GetMapping("/pending")
    @PreAuthorize("hasRole('DEPARTMENT_HEAD') or hasRole('ADMIN')")
    public ResponseEntity<List<DepartmentNominationRequest>> getPendingRequests() {
        Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication();
        String username = auth.getName();

        // If Admin, maybe return all? Or allow param.
        // For now, implementing for Dept Head based on logged in user.
        // If Admin wants to see, they might need a different endpoint or param.
        // Assuming this endpoint is for the user to see *their* tasks.

        Employee employee = employeeService.findByEmployeeId(username)
                .orElseThrow(() -> new BusinessRuleException("Employee profile not found for user: " + username));

        return ResponseEntity.ok(service.getRequestsByDepartment(employee.getDepartment()));
    }

    @GetMapping("/{requestId}")
    @PreAuthorize("hasRole('DEPARTMENT_HEAD') or hasRole('ADMIN')")
    public ResponseEntity<DepartmentNominationRequest> getRequest(@PathVariable Long requestId) {
        // TODO: Add security check to ensure DH only sees their own dept request
        return ResponseEntity.ok(service.getRequest(requestId));
    }

    @GetMapping("/{requestId}/nominees")
    @PreAuthorize("hasRole('DEPARTMENT_HEAD') or hasRole('ADMIN')")
    public ResponseEntity<List<DepartmentNominee>> getNominees(@PathVariable Long requestId) {
        // TODO: Add security check
        return ResponseEntity.ok(service.getNominees(requestId));
    }

    @PostMapping("/{requestId}/nominees")
    @PreAuthorize("hasRole('DEPARTMENT_HEAD')")
    public ResponseEntity<DepartmentNominee> addNominee(
            @PathVariable Long requestId,
            @RequestParam String employeeId) {
        Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication();
        return ResponseEntity.ok(service.addNominee(requestId, employeeId, auth.getName()));
    }

    @DeleteMapping("/nominees/{nomineeId}")
    @PreAuthorize("hasRole('DEPARTMENT_HEAD')")
    public ResponseEntity<Void> removeNominee(@PathVariable Long nomineeId) {
        service.removeNominee(nomineeId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{requestId}/submit")
    @PreAuthorize("hasRole('DEPARTMENT_HEAD')")
    public ResponseEntity<DepartmentNominationRequest> submitRequest(@PathVariable Long requestId) {
        Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication();
        return ResponseEntity.ok(service.submitNomination(requestId, auth.getName()));
    }

    @PostMapping("/{requestId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> approveRequest(@PathVariable Long requestId) {
        Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication();
        workflowService.approveNominations(requestId, auth.getName());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{requestId}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> rejectRequest(
            @PathVariable Long requestId,
            @RequestBody String reason) {
        Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication();
        workflowService.rejectNominations(requestId, auth.getName(), reason);
        return ResponseEntity.ok().build();
    }
}
