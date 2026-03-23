package com.enterprise.inventory.infrastructure.adapter.out;

import com.enterprise.inventory.domain.model.Product;
import com.enterprise.inventory.domain.port.out.ProductRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ProductJpaRepository implements ProductRepository {

    @PersistenceContext(unitName = "inventory-pu")
    private EntityManager em;

    @Override
    public List<Product> findAll(int offset, int limit) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Product> cq = cb.createQuery(Product.class);
        Root<Product> root = cq.from(Product.class);
        cq.select(root).orderBy(cb.desc(root.get("createdAt")));

        TypedQuery<Product> query = em.createQuery(cq);
        query.setFirstResult(offset);
        query.setMaxResults(limit);
        return query.getResultList();
    }

    @Override
    public long count() {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        cq.select(cb.count(cq.from(Product.class)));
        return em.createQuery(cq).getSingleResult();
    }

    @Override
    public Optional<Product> findById(Long id) {
        Product product = em.find(Product.class, id);
        return Optional.ofNullable(product);
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        TypedQuery<Product> query = em.createQuery(
                "SELECT p FROM Product p WHERE p.sku = :sku", Product.class);
        query.setParameter("sku", sku);
        List<Product> results = query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public List<Product> searchByName(String name) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Product> cq = cb.createQuery(Product.class);
        Root<Product> root = cq.from(Product.class);
        cq.select(root).where(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
        return em.createQuery(cq).getResultList();
    }

    @Override
    public Product save(Product product) {
        em.persist(product);
        em.flush();
        return product;
    }

    @Override
    public Product update(Product product) {
        Product merged = em.merge(product);
        em.flush();
        return merged;
    }

    @Override
    public void deleteById(Long id) {
        Product product = em.find(Product.class, id);
        if (product != null) {
            em.remove(product);
        }
    }

    @Override
    public List<Product> findAll() {
        return em.createQuery("SELECT p FROM Product p ORDER BY p.name", Product.class)
                .getResultList();
    }

    @Override
    public List<Product> findByQuantityLessThan(int threshold) {
        return em.createQuery(
                        "SELECT p FROM Product p WHERE p.quantity < :threshold ORDER BY p.quantity ASC", Product.class)
                .setParameter("threshold", threshold)
                .getResultList();
    }
}
