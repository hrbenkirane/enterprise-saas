package com.enterprise.inventory.domain.port.out;

import com.enterprise.inventory.domain.model.Supplier;
import java.util.List;
import java.util.Optional;

public interface SupplierRepository {
    List<Supplier> findAll();
    Optional<Supplier> findById(Long id);
    Optional<Supplier> findByEmail(String email);
    Supplier save(Supplier supplier);
    Supplier update(Supplier supplier);
    void deleteById(Long id);
    long countProductsBySupplier(Long supplierId);
}
