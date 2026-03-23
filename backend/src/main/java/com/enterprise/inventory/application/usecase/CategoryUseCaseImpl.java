package com.enterprise.inventory.application.usecase;

import com.enterprise.inventory.application.dto.CategoryDTO;
import com.enterprise.inventory.application.mapper.CategoryMapper;
import com.enterprise.inventory.domain.model.Category;
import com.enterprise.inventory.domain.port.in.CategoryUseCase;
import com.enterprise.inventory.domain.port.out.CategoryRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
@Transactional
public class CategoryUseCaseImpl implements CategoryUseCase {

    @Inject
    private CategoryRepository categoryRepository;

    @Override
    public List<CategoryDTO> findAll() {
        return CategoryMapper.toDTOList(categoryRepository.findAll());
    }

    @Override
    public Optional<CategoryDTO> findById(Long id) {
        return categoryRepository.findById(id).map(CategoryMapper::toDTO);
    }

    @Override
    public CategoryDTO create(CategoryDTO categoryDTO) {
        if (categoryDTO.name() == null || categoryDTO.name().isBlank()) {
            throw new IllegalArgumentException("Category name is required");
        }

        categoryRepository.findByName(categoryDTO.name()).ifPresent(c -> {
            throw new IllegalArgumentException("Category with name '" + categoryDTO.name() + "' already exists");
        });

        Category category = CategoryMapper.toEntity(categoryDTO);
        Category saved = categoryRepository.save(category);
        return CategoryMapper.toDTO(saved);
    }

    @Override
    public CategoryDTO update(Long id, CategoryDTO categoryDTO) {
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + id));

        existing.setName(categoryDTO.name());
        existing.setDescription(categoryDTO.description());

        Category updated = categoryRepository.update(existing);
        return CategoryMapper.toDTO(updated);
    }

    @Override
    public void delete(Long id) {
        categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + id));

        long productCount = categoryRepository.countProductsInCategory(id);
        if (productCount > 0) {
            throw new IllegalStateException("Cannot delete category with " + productCount + " associated products");
        }

        categoryRepository.deleteById(id);
    }
}
