package com.enterprise.inventory.domain.port.in;

import com.enterprise.inventory.application.dto.CategoryDTO;
import java.util.List;
import java.util.Optional;

public interface CategoryUseCase {
    List<CategoryDTO> findAll();
    Optional<CategoryDTO> findById(Long id);
    CategoryDTO create(CategoryDTO categoryDTO);
    CategoryDTO update(Long id, CategoryDTO categoryDTO);
    void delete(Long id);
}
