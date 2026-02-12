package com.psu.training.nomination;

import com.psu.training.nomination.domain.DepartmentNominee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DepartmentNomineeRepository extends JpaRepository<DepartmentNominee, Long> {
    List<DepartmentNominee> findByRequestId(Long requestId);

    void deleteByRequestId(Long requestId);
}
