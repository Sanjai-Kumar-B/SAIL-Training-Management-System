package com.psu.training.governance.repository;

import com.psu.training.governance.domain.GovernanceAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GovernanceAuditLogRepository extends JpaRepository<GovernanceAuditLog, Long> {
    List<GovernanceAuditLog> findByProgramIdOrderByActionTimestampDesc(Long programId);
}
