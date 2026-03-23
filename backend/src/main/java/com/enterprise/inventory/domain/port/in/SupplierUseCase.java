package com.enterprise.inventory.domain.port.in;

import com.enterprise.inventory.application.dto.SupplierDTO;
import java.util.List;
import java.util.Optional;

public interface SupplierUseCase {
    List<SupplierDTO> findAll();
    Optional<SupplierDTO> findById(Long id);
    SupplierDTO create(SupplierDTO supplierDTO);
    SupplierDTO update(Long id, SupplierDTO supplierDTO);
    void delete(Long id);
}
