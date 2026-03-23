package com.enterprise.inventory.unit;

import com.enterprise.inventory.application.dto.ReportDTO;
import com.enterprise.inventory.application.usecase.ReportUseCaseImpl;
import com.enterprise.inventory.domain.model.Category;
import com.enterprise.inventory.domain.model.Product;
import com.enterprise.inventory.domain.model.Supplier;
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
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportUseCaseImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private ProductDomainService productDomainService;

    @InjectMocks
    private ReportUseCaseImpl reportUseCase;

    private List<Product> sampleProducts;

    @BeforeEach
    void setUp() {
        Product p1 = new Product("Mouse", "desc", "SKU-001", new BigDecimal("29.99"), 100);
        p1.setId(1L);
        Product p2 = new Product("Keyboard", "desc", "SKU-002", new BigDecimal("89.99"), 5);
        p2.setId(2L);
        Product p3 = new Product("Monitor", "desc", "SKU-003", new BigDecimal("299.99"), 0);
        p3.setId(3L);
        sampleProducts = List.of(p1, p2, p3);
    }

    @Test
    void getInventorySummary_shouldReturnCorrectStats() {
        when(productRepository.findAll()).thenReturn(sampleProducts);
        when(categoryRepository.findAll()).thenReturn(List.of(new Category("Electronics", "desc")));
        when(supplierRepository.findAll()).thenReturn(List.of(new Supplier("TechCorp", "John", "j@t.com", "555", "123")));
        when(productDomainService.calculateTotalInventoryValue(sampleProducts)).thenReturn(new BigDecimal("5000.00"));
        when(productDomainService.isLowStock(any())).thenReturn(false, true, true);
        when(productDomainService.isOutOfStock(any())).thenReturn(false, false, true);

        ReportDTO.InventorySummary summary = reportUseCase.getInventorySummary();

        assertEquals(3, summary.totalProducts());
        assertEquals(1, summary.totalCategories());
        assertEquals(1, summary.totalSuppliers());
        assertEquals(new BigDecimal("5000.00"), summary.totalInventoryValue());
        assertEquals(2, summary.lowStockCount());
        assertEquals(1, summary.outOfStockCount());
    }

    @Test
    void getLowStockReport_shouldReturnLowStockItems() {
        Product lowStock = new Product("Mouse", "desc", "SKU-001", new BigDecimal("29.99"), 3);
        lowStock.setId(1L);
        when(productRepository.findByQuantityLessThan(10)).thenReturn(List.of(lowStock));

        List<ReportDTO.LowStockItem> items = reportUseCase.getLowStockReport(10);

        assertEquals(1, items.size());
        assertEquals("Mouse", items.get(0).productName());
        assertEquals(3, items.get(0).quantity());
    }

    @Test
    void getCategoryDistribution_shouldReturnDistribution() {
        Category cat = new Category("Electronics", "desc");
        cat.setId(1L);
        cat.setProducts(new ArrayList<>(sampleProducts));
        when(categoryRepository.findAll()).thenReturn(List.of(cat));
        when(productDomainService.calculateTotalInventoryValue(any())).thenReturn(new BigDecimal("1000.00"));

        List<ReportDTO.CategoryDistribution> dist = reportUseCase.getCategoryDistribution();

        assertEquals(1, dist.size());
        assertEquals("Electronics", dist.get(0).categoryName());
        assertEquals(3, dist.get(0).productCount());
    }

    @Test
    void getSupplierReport_shouldReturnReport() {
        Supplier sup = new Supplier("TechCorp", "John", "j@t.com", "555", "123");
        sup.setId(1L);
        sup.setProducts(new ArrayList<>(sampleProducts));
        when(supplierRepository.findAll()).thenReturn(List.of(sup));
        when(productDomainService.calculateTotalInventoryValue(any())).thenReturn(new BigDecimal("2000.00"));

        List<ReportDTO.SupplierReport> report = reportUseCase.getSupplierReport();

        assertEquals(1, report.size());
        assertEquals("TechCorp", report.get(0).companyName());
        assertEquals(3, report.get(0).productCount());
    }
}
