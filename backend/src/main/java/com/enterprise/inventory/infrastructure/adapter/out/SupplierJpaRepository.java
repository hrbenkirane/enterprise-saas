package com.enterprise.inventory.infrastructure.adapter.out;

import com.enterprise.inventory.domain.model.Supplier;
import com.enterprise.inventory.domain.port.out.SupplierRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class SupplierJpaRepository implements SupplierRepository {

    @PersistenceContext(unitName = "inventory-pu")
    private EntityManager em;

    @Override
    public List<Supplier> findAll() {
        return em.createQuery("SELECT s FROM Supplier s ORDER BY s.companyName", Supplier.class)
                .getResultList();
    }

    @Override
    public Optional<Supplier> findById(Long id) {
        return Optional.ofNullable(em.find(Supplier.class, id));
    }

    @Override
    public Optional<Supplier> findByEmail(String email) {
        TypedQuery<Supplier> query = em.createQuery(
                "SELECT s FROM Supplier s WHERE s.email = :email", Supplier.class);
        query.setParameter("email", email);
        List<Supplier> results = query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public Supplier save(Supplier supplier) {
        em.persist(supplier);
        em.flush();
        return supplier;
    }

    @Override
    public Supplier update(Supplier supplier) {
        Supplier merged = em.merge(supplier);
        em.flush();
        return merged;
    }

    @Override
    public void deleteById(Long id) {
        Supplier supplier = em.find(Supplier.class, id);
        if (supplier != null) {
            em.remove(supplier);
        }
    }

    @Override
    public long countProductsBySupplier(Long supplierId) {
        return em.createQuery(
                        "SELECT COUNT(p) FROM Product p WHERE p.supplier.id = :supplierId", Long.class)
                .setParameter("supplierId", supplierId)
                .getSingleResult();
    }
}
