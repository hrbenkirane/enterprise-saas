package com.enterprise.inventory.application.usecase;

import com.enterprise.inventory.application.dto.BatchImportResult;
import com.enterprise.inventory.application.dto.PageResponse;
import com.enterprise.inventory.application.dto.ProductDTO;
import com.enterprise.inventory.application.mapper.ProductMapper;
import com.enterprise.inventory.domain.model.AuditLog;
import com.enterprise.inventory.domain.model.Category;
import com.enterprise.inventory.domain.model.Product;
import com.enterprise.inventory.domain.model.Supplier;
import com.enterprise.inventory.domain.port.in.ProductUseCase;
import com.enterprise.inventory.domain.port.out.AuditLogRepository;
import com.enterprise.inventory.domain.port.out.CategoryRepository;
import com.enterprise.inventory.domain.port.out.ProductRepository;
import com.enterprise.inventory.domain.port.out.SupplierRepository;
import com.enterprise.inventory.domain.service.ProductDomainService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
@Transactional
public class ProductUseCaseImpl implements ProductUseCase {

    @Inject
    private ProductRepository productRepository;

    @Inject
    private CategoryRepository categoryRepository;

    @Inject
    private SupplierRepository supplierRepository;

    @Inject
    private AuditLogRepository auditLogRepository;

    @Inject
    private ProductDomainService productDomainService;

    @Override
    public PageResponse<ProductDTO> findAll(int page, int size) {
        int offset = page * size;
        List<Product> products = productRepository.findAll(offset, size);
        long totalElements = productRepository.count();
        int totalPages = (int) Math.ceil((double) totalElements / size);

        List<ProductDTO> dtos = ProductMapper.toDTOList(products);
        return new PageResponse<>(dtos, page, size, totalElements, totalPages);
    }

    @Override
    public Optional<ProductDTO> findById(Long id) {
        return productRepository.findById(id).map(ProductMapper::toDTO);
    }

    @Override
    public ProductDTO create(ProductDTO productDTO) {
        Product product = ProductMapper.toEntity(productDTO);

        List<String> errors = productDomainService.validateProduct(product);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Validation failed: " + String.join(", ", errors));
        }

        if (productDTO.categoryId() != null) {
            Category category = categoryRepository.findById(productDTO.categoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + productDTO.categoryId()));
            product.setCategory(category);
        }

        if (productDTO.supplierId() != null) {
            Supplier supplier = supplierRepository.findById(productDTO.supplierId())
                    .orElseThrow(() -> new IllegalArgumentException("Supplier not found with id: " + productDTO.supplierId()));
            product.setSupplier(supplier);
        }

        Product saved = productRepository.save(product);

        auditLogRepository.save(new AuditLog("Product", saved.getId(), "CREATE",
                "Created product: " + saved.getName(), "system"));

        return ProductMapper.toDTO(saved);
    }

    @Override
    public ProductDTO update(Long id, ProductDTO productDTO) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + id));

        existing.setName(productDTO.name());
        existing.setDescription(productDTO.description());
        existing.setSku(productDTO.sku());
        existing.setPrice(productDTO.price());
        existing.setQuantity(productDTO.quantity());

        List<String> errors = productDomainService.validateProduct(existing);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Validation failed: " + String.join(", ", errors));
        }

        if (productDTO.categoryId() != null) {
            Category category = categoryRepository.findById(productDTO.categoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + productDTO.categoryId()));
            existing.setCategory(category);
        } else {
            existing.setCategory(null);
        }

        if (productDTO.supplierId() != null) {
            Supplier supplier = supplierRepository.findById(productDTO.supplierId())
                    .orElseThrow(() -> new IllegalArgumentException("Supplier not found with id: " + productDTO.supplierId()));
            existing.setSupplier(supplier);
        } else {
            existing.setSupplier(null);
        }

        Product updated = productRepository.update(existing);

        auditLogRepository.save(new AuditLog("Product", updated.getId(), "UPDATE",
                "Updated product: " + updated.getName(), "system"));

        return ProductMapper.toDTO(updated);
    }

    @Override
    public void delete(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + id));

        productRepository.deleteById(id);

        auditLogRepository.save(new AuditLog("Product", id, "DELETE",
                "Deleted product: " + product.getName(), "system"));
    }

    @Override
    public List<ProductDTO> searchByName(String name) {
        return ProductMapper.toDTOList(productRepository.searchByName(name));
    }

    @Override
    public BatchImportResult importBatch(List<ProductDTO> products) {
        int successCount = 0;
        int failureCount = 0;
        List<String> errors = new ArrayList<>();

        for (int i = 0; i < products.size(); i++) {
            try {
                create(products.get(i));
                successCount++;
            } catch (Exception e) {
                failureCount++;
                errors.add("Row " + (i + 1) + ": " + e.getMessage());
            }
        }

        return new BatchImportResult(products.size(), successCount, failureCount, errors);
    }

    @Override
    public List<ProductDTO> exportAll() {
        return ProductMapper.toDTOList(productRepository.findAll());
    }
}
