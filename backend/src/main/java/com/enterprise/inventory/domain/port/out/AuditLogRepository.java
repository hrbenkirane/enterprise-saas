package com.enterprise.inventory.domain.port.out;

import com.enterprise.inventory.domain.model.AuditLog;
import java.util.List;

public interface AuditLogRepository {
    AuditLog save(AuditLog auditLog);
    List<AuditLog> findByEntityTypeAndEntityId(String entityType, Long entityId);
    List<AuditLog> findAll();
}
