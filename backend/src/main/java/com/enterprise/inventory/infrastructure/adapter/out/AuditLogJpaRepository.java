package com.enterprise.inventory.infrastructure.adapter.out;

import com.enterprise.inventory.domain.model.AuditLog;
import com.enterprise.inventory.domain.port.out.AuditLogRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@ApplicationScoped
public class AuditLogJpaRepository implements AuditLogRepository {

    @PersistenceContext(unitName = "inventory-pu")
    private EntityManager em;

    @Override
    public AuditLog save(AuditLog auditLog) {
        em.persist(auditLog);
        em.flush();
        return auditLog;
    }

    @Override
    public List<AuditLog> findByEntityTypeAndEntityId(String entityType, Long entityId) {
        return em.createQuery(
                        "SELECT a FROM AuditLog a WHERE a.entityType = :entityType AND a.entityId = :entityId ORDER BY a.timestamp DESC",
                        AuditLog.class)
                .setParameter("entityType", entityType)
                .setParameter("entityId", entityId)
                .getResultList();
    }

    @Override
    public List<AuditLog> findAll() {
        return em.createQuery("SELECT a FROM AuditLog a ORDER BY a.timestamp DESC", AuditLog.class)
                .getResultList();
    }
}
