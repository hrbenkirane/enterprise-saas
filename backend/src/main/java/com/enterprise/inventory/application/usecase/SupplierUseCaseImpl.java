package com.enterprise.inventory.application.usecase;

import com.enterprise.inventory.application.dto.SupplierDTO;
import com.enterprise.inventory.application.mapper.SupplierMapper;
import com.enterprise.inventory.domain.model.Supplier;
import com.enterprise.inventory.domain.port.in.SupplierUseCase;
import com.enterprise.inventory.domain.port.out.SupplierRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
@Transactional
public class SupplierUseCaseImpl implements SupplierUseCase {

    @Inject
    private SupplierRepository supplierRepository;

    @Override
    public List<SupplierDTO> findAll() {
        return SupplierMapper.toDTOList(supplierRepository.findAll());
    }

    @Override
    public Optional<SupplierDTO> findById(Long id) {
        return supplierRepository.findById(id).map(SupplierMapper::toDTO);
    }

    @Override
    public SupplierDTO create(SupplierDTO supplierDTO) {
        if (supplierDTO.companyName() == null || supplierDTO.companyName().isBlank()) {
            throw new IllegalArgumentException("Company name is required");
        }

        if (supplierDTO.email() != null && !supplierDTO.email().isBlank()) {
            supplierRepository.findByEmail(supplierDTO.email()).ifPresent(s -> {
                throw new IllegalArgumentException("Supplier with email '" + supplierDTO.email() + "' already exists");
            });
        }

        Supplier supplier = SupplierMapper.toEntity(supplierDTO);
        Supplier saved = supplierRepository.save(supplier);
        return SupplierMapper.toDTO(saved);
    }

    @Override
    public SupplierDTO update(Long id, SupplierDTO supplierDTO) {
        Supplier existing = supplierRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Supplier not found with id: " + id));

        existing.setCompanyName(supplierDTO.companyName());
        existing.setContactName(supplierDTO.contactName());
        existing.setEmail(supplierDTO.email());
        existing.setPhone(supplierDTO.phone());
        existing.setAddress(supplierDTO.address());

        Supplier updated = supplierRepository.update(existing);
        return SupplierMapper.toDTO(updated);
    }

    @Override
    public void delete(Long id) {
        supplierRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Supplier not found with id: " + id));

        long productCount = supplierRepository.countProductsBySupplier(id);
        if (productCount > 0) {
            throw new IllegalStateException("Cannot delete supplier with " + productCount + " associated products");
        }

        supplierRepository.deleteById(id);
    }
}
