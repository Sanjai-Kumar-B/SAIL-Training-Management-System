package com.psu.training.employee;

import com.psu.training.audit.domain.AuditAction;
import com.psu.training.audit.AuditService;
import com.psu.training.common.exception.BusinessRuleException;
import com.psu.training.employee.domain.Employee;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing employee snapshots.
 * 
 * This service enforces business rules:
 * - Each employee can have only one snapshot per month
 * - Snapshots are immutable once created (updates create new snapshots)
 * - All data access goes through this service layer
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final AuditService auditService;

    /**
     * Create a new employee snapshot for a specific month.
     * 
     * @param employee Employee data
     * @return Created employee snapshot
     * @throws BusinessRuleException if snapshot already exists for this month
     */
    public Employee createSnapshot(Employee employee) {
        log.info("Creating employee snapshot for {} in month {}",
                employee.getEmployeeId(), employee.getSnapshotMonth());

        // Business rule: Only one snapshot per employee per month
        if (employeeRepository.existsByEmployeeIdAndMonth(
                employee.getEmployeeId(), employee.getSnapshotMonth())) {
            throw new BusinessRuleException(
                    String.format("Snapshot already exists for employee %s in month %s",
                            employee.getEmployeeId(), employee.getSnapshotMonth()));
        }

        Employee savedEmployee = employeeRepository.save(employee);

        // Audit the employee snapshot creation
        auditService.logAction(
                "Employee",
                savedEmployee.getEmployeeId(),
                AuditAction.EMPLOYEE_SNAPSHOT,
                savedEmployee.getCreatedBy(),
                null,
                String.format("Snapshot for %s", savedEmployee.getSnapshotMonth()),
                String.format("%s - %s - %s",
                        savedEmployee.getName(),
                        savedEmployee.getDepartment(),
                        savedEmployee.getDesignation()));

        return savedEmployee;
    }

    /**
     * Find employee snapshot for a specific month.
     * 
     * @param employeeId Employee ID
     * @param month      Snapshot month
     * @return Employee snapshot if found
     */
    @Transactional(readOnly = true)
    public Optional<Employee> findByEmployeeIdAndMonth(String employeeId, YearMonth month) {
        log.debug("Finding employee {} for month {}", employeeId, month);
        return employeeRepository.findByEmployeeIdAndMonth(employeeId, month);
    }

    /**
     * Find all active employees for a given month.
     * 
     * @param month Snapshot month
     * @return List of active employees
     */
    @Transactional(readOnly = true)
    public List<Employee> findActiveEmployeesByMonth(YearMonth month) {
        log.debug("Finding active employees for month {}", month);
        return employeeRepository.findActiveEmployeesByMonth(month);
    }

    /**
     * Find all employees in a department for a given month.
     * 
     * @param department Department name
     * @param month      Snapshot month
     * @return List of employees in the department
     */
    @Transactional(readOnly = true)
    public List<Employee> findByDepartmentAndMonth(String department, YearMonth month) {
        log.debug("Finding employees in department {} for month {}", department, month);
        return employeeRepository.findByDepartmentAndMonth(department, month);
    }

    /**
     * Find all snapshots for a specific employee across all months.
     * 
     * @param employeeId Employee ID
     * @return List of employee snapshots ordered by month (descending)
     */
    @Transactional(readOnly = true)
    public List<Employee> findEmployeeHistory(String employeeId) {
        log.debug("Finding all snapshots for employee {}", employeeId);
        return employeeRepository.findAllSnapshotsByEmployeeId(employeeId);
    }

    /**
     * Update employee details by creating a new snapshot.
     * This maintains immutability of historical snapshots.
     * 
     * @param employee Updated employee data
     * @return New employee snapshot
     */
    public Employee updateEmployee(Employee employee) {
        log.info("Updating employee {} for month {}",
                employee.getEmployeeId(), employee.getSnapshotMonth());

        // This will create a new snapshot for the month
        // If snapshot exists, it will throw BusinessRuleException
        return createSnapshot(employee);
    }

    /**
     * Check if an employee exists in a specific month.
     * 
     * @param employeeId Employee ID
     * @param month      Snapshot month
     * @return true if employee snapshot exists
     */
    @Transactional(readOnly = true)
    public boolean existsInMonth(String employeeId, YearMonth month) {
        return employeeRepository.existsByEmployeeIdAndMonth(employeeId, month);
    }

    /**
     * Find the latest snapshot for a specific employee.
     * 
     * @param employeeId Employee ID
     * @return Employee snapshot if found
     */
    @Transactional(readOnly = true)
    public Optional<Employee> findByEmployeeId(String employeeId) {
        log.debug("Finding latest snapshot for employee {}", employeeId);
        return employeeRepository.findFirstByEmployeeIdOrderBySnapshotMonthDesc(employeeId);
    }

    /**
     * Get all distinct departments.
     */
    @Transactional(readOnly = true)
    public List<String> getAllDepartments() {
        return employeeRepository.findDistinctDepartments();
    }
}
