package com.testingSecurity.beCareful.roleapplication.audit;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationAuditLogRepository extends JpaRepository<ApplicationAuditLog, String> {
}
