package com.enterprise.inventory.application.mapper;

import com.enterprise.inventory.application.dto.CategoryDTO;
import com.enterprise.inventory.domain.model.Category;
import java.util.List;
import java.util.stream.Collectors;

public final class CategoryMapper {

    private CategoryMapper() {}

    public static CategoryDTO toDTO(Category category) {
        if (category == null) return null;
        int productCount = category.getProducts() != null ? category.getProducts().size() : 0;
        return new CategoryDTO(
                category.getId(),
                category.getName(),
                category.getDescription(),
                productCount
        );
    }

    public static Category toEntity(CategoryDTO dto) {
        if (dto == null) return null;
        Category category = new Category();
        category.setId(dto.id());
        category.setName(dto.name());
        category.setDescription(dto.description());
        return category;
    }

    public static List<CategoryDTO> toDTOList(List<Category> categories) {
        if (categories == null) return List.of();
        return categories.stream()
                .map(CategoryMapper::toDTO)
                .collect(Collectors.toList());
    }
}
