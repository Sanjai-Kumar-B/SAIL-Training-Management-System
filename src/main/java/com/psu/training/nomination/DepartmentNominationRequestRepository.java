package com.psu.training.nomination;

import com.psu.training.nomination.domain.DepartmentNominationRequest;
import com.psu.training.nomination.domain.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentNominationRequestRepository extends JpaRepository<DepartmentNominationRequest, Long> {
    List<DepartmentNominationRequest> findByCampaignId(Long campaignId);

    List<DepartmentNominationRequest> findByDepartmentAndStatus(String department, RequestStatus status);

    Optional<DepartmentNominationRequest> findByCampaignIdAndDepartment(Long campaignId, String department);
}
