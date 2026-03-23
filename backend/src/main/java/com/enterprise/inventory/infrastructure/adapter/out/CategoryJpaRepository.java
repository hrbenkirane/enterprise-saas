package com.enterprise.inventory.infrastructure.adapter.out;

import com.enterprise.inventory.domain.model.Category;
import com.enterprise.inventory.domain.port.out.CategoryRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class CategoryJpaRepository implements CategoryRepository {

    @PersistenceContext(unitName = "inventory-pu")
    private EntityManager em;

    @Override
    public List<Category> findAll() {
        return em.createQuery("SELECT c FROM Category c ORDER BY c.name", Category.class)
                .getResultList();
    }

    @Override
    public Optional<Category> findById(Long id) {
        return Optional.ofNullable(em.find(Category.class, id));
    }

    @Override
    public Optional<Category> findByName(String name) {
        TypedQuery<Category> query = em.createQuery(
                "SELECT c FROM Category c WHERE c.name = :name", Category.class);
        query.setParameter("name", name);
        List<Category> results = query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public Category save(Category category) {
        em.persist(category);
        em.flush();
        return category;
    }

    @Override
    public Category update(Category category) {
        Category merged = em.merge(category);
        em.flush();
        return merged;
    }

    @Override
    public void deleteById(Long id) {
        Category category = em.find(Category.class, id);
        if (category != null) {
            em.remove(category);
        }
    }

    @Override
    public long countProductsInCategory(Long categoryId) {
        return em.createQuery(
                        "SELECT COUNT(p) FROM Product p WHERE p.category.id = :categoryId", Long.class)
                .setParameter("categoryId", categoryId)
                .getSingleResult();
    }
}
