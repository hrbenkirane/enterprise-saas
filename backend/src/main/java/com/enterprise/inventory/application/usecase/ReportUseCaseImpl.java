package com.enterprise.inventory.application.usecase;

import com.enterprise.inventory.application.dto.ReportDTO;
import com.enterprise.inventory.domain.model.Category;
import com.enterprise.inventory.domain.model.Product;
import com.enterprise.inventory.domain.model.Supplier;
import com.enterprise.inventory.domain.port.in.ReportUseCase;
import com.enterprise.inventory.domain.port.out.CategoryRepository;
import com.enterprise.inventory.domain.port.out.ProductRepository;
import com.enterprise.inventory.domain.port.out.SupplierRepository;
import com.enterprise.inventory.domain.service.ProductDomainService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
@Transactional
public class ReportUseCaseImpl implements ReportUseCase {

    @Inject
    private ProductRepository productRepository;

    @Inject
    private CategoryRepository categoryRepository;

    @Inject
    private SupplierRepository supplierRepository;

    @Inject
    private ProductDomainService productDomainService;

    @Override
    public ReportDTO.InventorySummary getInventorySummary() {
        List<Product> allProducts = productRepository.findAll();
        List<Category> allCategories = categoryRepository.findAll();
        List<Supplier> allSuppliers = supplierRepository.findAll();

        BigDecimal totalValue = productDomainService.calculateTotalInventoryValue(allProducts);

        long lowStockCount = allProducts.stream()
                .filter(productDomainService::isLowStock)
                .count();

        long outOfStockCount = allProducts.stream()
                .filter(productDomainService::isOutOfStock)
                .count();

        return new ReportDTO.InventorySummary(
                allProducts.size(),
                allCategories.size(),
                allSuppliers.size(),
                totalValue,
                lowStockCount,
                outOfStockCount
        );
    }

    @Override
    public List<ReportDTO.LowStockItem> getLowStockReport(int threshold) {
        List<Product> lowStockProducts = productRepository.findByQuantityLessThan(threshold);

        return lowStockProducts.stream()
                .map(p -> new ReportDTO.LowStockItem(
                        p.getId(),
                        p.getName(),
                        p.getSku(),
                        p.getQuantity(),
                        p.getCategory() != null ? p.getCategory().getName() : "Uncategorized",
                        p.getSupplier() != null ? p.getSupplier().getCompanyName() : "No supplier"
                ))
                .collect(Collectors.toList());
    }

    @Override
    public List<ReportDTO.CategoryDistribution> getCategoryDistribution() {
        List<Category> categories = categoryRepository.findAll();

        return categories.stream()
                .map(cat -> {
                    List<Product> products = cat.getProducts();
                    long productCount = products != null ? products.size() : 0;
                    BigDecimal totalValue = products != null
                            ? productDomainService.calculateTotalInventoryValue(products)
                            : BigDecimal.ZERO;
                    return new ReportDTO.CategoryDistribution(
                            cat.getId(),
                            cat.getName(),
                            productCount,
                            totalValue
                    );
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<ReportDTO.SupplierReport> getSupplierReport() {
        List<Supplier> suppliers = supplierRepository.findAll();

        return suppliers.stream()
                .map(sup -> {
                    List<Product> products = sup.getProducts();
                    long productCount = products != null ? products.size() : 0;
                    BigDecimal totalValue = products != null
                            ? productDomainService.calculateTotalInventoryValue(products)
                            : BigDecimal.ZERO;
                    return new ReportDTO.SupplierReport(
                            sup.getId(),
                            sup.getCompanyName(),
                            productCount,
                            totalValue
                    );
                })
                .collect(Collectors.toList());
    }
}
