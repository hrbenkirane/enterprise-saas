package com.enterprise.inventory.unit;

import com.enterprise.inventory.application.dto.BatchImportResult;
import com.enterprise.inventory.application.dto.PageResponse;
import com.enterprise.inventory.application.dto.ProductDTO;
import com.enterprise.inventory.application.usecase.ProductUseCaseImpl;
import com.enterprise.inventory.domain.model.Category;
import com.enterprise.inventory.domain.model.Product;
import com.enterprise.inventory.domain.model.Supplier;
import com.enterprise.inventory.domain.port.out.AuditLogRepository;
import com.enterprise.inventory.domain.port.out.CategoryRepository;
import com.enterprise.inventory.domain.port.out.ProductRepository;
import com.enterprise.inventory.domain.port.out.SupplierRepository;
import com.enterprise.inventory.domain.service.ProductDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductUseCaseImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private AuditLogRepository auditLogRepository;

    @Mock
    private ProductDomainService productDomainService;

    @InjectMocks
    private ProductUseCaseImpl productUseCase;

    private Product sampleProduct;
    private ProductDTO sampleDTO;

    @BeforeEach
    void setUp() {
        Category category = new Category("Electronics", "Electronic devices");
        category.setId(1L);

        Supplier supplier = new Supplier("TechCorp", "John", "john@tech.com", "555-0101", "123 St");
        supplier.setId(1L);

        sampleProduct = new Product("Wireless Mouse", "Ergonomic mouse", "ELEC-001", new BigDecimal("29.99"), 100);
        sampleProduct.setId(1L);
        sampleProduct.setCategory(category);
        sampleProduct.setSupplier(supplier);
        sampleProduct.setCreatedAt(LocalDateTime.now());
        sampleProduct.setUpdatedAt(LocalDateTime.now());

        sampleDTO = new ProductDTO(null, "Wireless Mouse", "Ergonomic mouse", "ELEC-001",
                new BigDecimal("29.99"), 100, 1L, "Electronics", 1L, "TechCorp", null, null);
    }

    @Test
    void findAll_shouldReturnPageResponse() {
        when(productRepository.findAll(0, 20)).thenReturn(List.of(sampleProduct));
        when(productRepository.count()).thenReturn(1L);

        PageResponse<ProductDTO> result = productUseCase.findAll(0, 20);

        assertNotNull(result);
        assertEquals(1, result.content().size());
        assertEquals(0, result.page());
        assertEquals(20, result.size());
        assertEquals(1, result.totalElements());
    }

    @Test
    void findById_shouldReturnProduct_whenExists() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        Optional<ProductDTO> result = productUseCase.findById(1L);

        assertTrue(result.isPresent());
        assertEquals("Wireless Mouse", result.get().name());
    }

    @Test
    void findById_shouldReturnEmpty_whenNotExists() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<ProductDTO> result = productUseCase.findById(999L);

        assertFalse(result.isPresent());
    }

    @Test
    void create_shouldSaveAndReturnProduct() {
        when(productDomainService.validateProduct(any())).thenReturn(Collections.emptyList());
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(sampleProduct.getCategory()));
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(sampleProduct.getSupplier()));
        when(productRepository.save(any())).thenReturn(sampleProduct);
        when(auditLogRepository.save(any())).thenReturn(null);

        ProductDTO result = productUseCase.create(sampleDTO);

        assertNotNull(result);
        assertEquals("Wireless Mouse", result.name());
        verify(productRepository).save(any());
        verify(auditLogRepository).save(any());
    }

    @Test
    void create_shouldThrow_whenValidationFails() {
        when(productDomainService.validateProduct(any())).thenReturn(List.of("SKU is required"));

        assertThrows(IllegalArgumentException.class, () -> productUseCase.create(sampleDTO));
    }

    @Test
    void update_shouldUpdateAndReturnProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(productDomainService.validateProduct(any())).thenReturn(Collections.emptyList());
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(sampleProduct.getCategory()));
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(sampleProduct.getSupplier()));
        when(productRepository.update(any())).thenReturn(sampleProduct);
        when(auditLogRepository.save(any())).thenReturn(null);

        ProductDTO result = productUseCase.update(1L, sampleDTO);

        assertNotNull(result);
        verify(productRepository).update(any());
    }

    @Test
    void update_shouldThrow_whenProductNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> productUseCase.update(999L, sampleDTO));
    }

    @Test
    void delete_shouldRemoveProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(auditLogRepository.save(any())).thenReturn(null);

        productUseCase.delete(1L);

        verify(productRepository).deleteById(1L);
        verify(auditLogRepository).save(any());
    }

    @Test
    void delete_shouldThrow_whenProductNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> productUseCase.delete(999L));
    }

    @Test
    void searchByName_shouldReturnMatchingProducts() {
        when(productRepository.searchByName("mouse")).thenReturn(List.of(sampleProduct));

        List<ProductDTO> results = productUseCase.searchByName("mouse");

        assertEquals(1, results.size());
        assertEquals("Wireless Mouse", results.get(0).name());
    }

    @Test
    void importBatch_shouldProcessAllProducts() {
        when(productDomainService.validateProduct(any())).thenReturn(Collections.emptyList());
        when(productRepository.save(any())).thenReturn(sampleProduct);
        when(auditLogRepository.save(any())).thenReturn(null);

        List<ProductDTO> batch = List.of(sampleDTO);
        BatchImportResult result = productUseCase.importBatch(batch);

        assertEquals(1, result.totalRows());
        assertEquals(1, result.successCount());
        assertEquals(0, result.failureCount());
    }

    @Test
    void exportAll_shouldReturnAllProducts() {
        when(productRepository.findAll()).thenReturn(List.of(sampleProduct));

        List<ProductDTO> results = productUseCase.exportAll();

        assertEquals(1, results.size());
    }
}
