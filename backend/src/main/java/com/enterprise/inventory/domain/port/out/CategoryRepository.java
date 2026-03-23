package com.enterprise.inventory.domain.port.out;

import com.enterprise.inventory.domain.model.Category;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository {
    List<Category> findAll();
    Optional<Category> findById(Long id);
    Optional<Category> findByName(String name);
    Category save(Category category);
    Category update(Category category);
    void deleteById(Long id);
    long countProductsInCategory(Long categoryId);
}
