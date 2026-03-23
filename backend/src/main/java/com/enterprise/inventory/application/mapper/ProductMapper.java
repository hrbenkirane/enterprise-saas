package com.enterprise.inventory.application.mapper;

import com.enterprise.inventory.application.dto.ProductDTO;
import com.enterprise.inventory.domain.model.Product;
import java.util.List;
import java.util.stream.Collectors;

public final class ProductMapper {

    private ProductMapper() {}

    public static ProductDTO toDTO(Product product) {
        if (product == null) return null;
        return new ProductDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getSku(),
                product.getPrice(),
                product.getQuantity(),
                product.getCategory() != null ? product.getCategory().getId() : null,
                product.getCategory() != null ? product.getCategory().getName() : null,
                product.getSupplier() != null ? product.getSupplier().getId() : null,
                product.getSupplier() != null ? product.getSupplier().getCompanyName() : null,
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    public static Product toEntity(ProductDTO dto) {
        if (dto == null) return null;
        Product product = new Product();
        product.setId(dto.id());
        product.setName(dto.name());
        product.setDescription(dto.description());
        product.setSku(dto.sku());
        product.setPrice(dto.price());
        product.setQuantity(dto.quantity());
        return product;
    }

    public static List<ProductDTO> toDTOList(List<Product> products) {
        if (products == null) return List.of();
        return products.stream()
                .map(ProductMapper::toDTO)
                .collect(Collectors.toList());
    }

    public static List<Product> toEntityList(List<ProductDTO> dtos) {
        if (dtos == null) return List.of();
        return dtos.stream()
                .map(ProductMapper::toEntity)
                .collect(Collectors.toList());
    }
}
