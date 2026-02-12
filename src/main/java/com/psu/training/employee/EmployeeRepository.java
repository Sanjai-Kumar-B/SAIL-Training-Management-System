package com.psu.training.employee;

import com.psu.training.employee.domain.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Employee entity.
 * 
 * Package-private to enforce access through EmployeeService only.
 * This ensures all business rules are enforced at the service layer.
 */
interface EmployeeRepository extends JpaRepository<Employee, Long> {

       /**
        * Find the most recent employee snapshot for a given employee ID and month.
        */
       @Query("SELECT e FROM Employee e WHERE e.employeeId = :employeeId " +
                     "AND e.snapshotMonth = :month")
       Optional<Employee> findByEmployeeIdAndMonth(
                     @Param("employeeId") String employeeId,
                     @Param("month") YearMonth month);

       /**
        * Find all active employees for a given month.
        */
       @Query("SELECT e FROM Employee e WHERE e.snapshotMonth = :month " +
                     "AND e.status = 'ACTIVE' ORDER BY e.name")
       List<Employee> findActiveEmployeesByMonth(@Param("month") YearMonth month);

       /**
        * Find all employees in a department for a given month.
        */
       @Query("SELECT e FROM Employee e WHERE e.department = :department " +
                     "AND e.snapshotMonth = :month ORDER BY e.name")
       List<Employee> findByDepartmentAndMonth(
                     @Param("department") String department,
                     @Param("month") YearMonth month);

       /**
        * Find all snapshots for a specific employee across all months.
        */
       @Query("SELECT e FROM Employee e WHERE e.employeeId = :employeeId " +
                     "ORDER BY e.snapshotMonth DESC")
       List<Employee> findAllSnapshotsByEmployeeId(@Param("employeeId") String employeeId);

       /**
        * Check if a snapshot exists for an employee in a specific month.
        */
       @Query("SELECT COUNT(e) > 0 FROM Employee e WHERE e.employeeId = :employeeId " +
                     "AND e.snapshotMonth = :month")
       boolean existsByEmployeeIdAndMonth(
                     @Param("employeeId") String employeeId,
                     @Param("month") YearMonth month);

       /**
        * Find the latest snapshot for a specific employee.
        * Spring Data JPA will automatically generate the query with LIMIT 1.
        */
       Optional<Employee> findFirstByEmployeeIdOrderBySnapshotMonthDesc(String employeeId);

       /**
        * Find all distinct departments.
        */
       @Query("SELECT DISTINCT e.department FROM Employee e ORDER BY e.department")
       List<String> findDistinctDepartments();
}
