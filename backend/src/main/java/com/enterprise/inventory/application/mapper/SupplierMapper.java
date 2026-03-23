package com.enterprise.inventory.application.mapper;

import com.enterprise.inventory.application.dto.SupplierDTO;
import com.enterprise.inventory.domain.model.Supplier;
import java.util.List;
import java.util.stream.Collectors;

public final class SupplierMapper {

    private SupplierMapper() {}

    public static SupplierDTO toDTO(Supplier supplier) {
        if (supplier == null) return null;
        int productCount = supplier.getProducts() != null ? supplier.getProducts().size() : 0;
        return new SupplierDTO(
                supplier.getId(),
                supplier.getCompanyName(),
                supplier.getContactName(),
                supplier.getEmail(),
                supplier.getPhone(),
                supplier.getAddress(),
                productCount
        );
    }

    public static Supplier toEntity(SupplierDTO dto) {
        if (dto == null) return null;
        Supplier supplier = new Supplier();
        supplier.setId(dto.id());
        supplier.setCompanyName(dto.companyName());
        supplier.setContactName(dto.contactName());
        supplier.setEmail(dto.email());
        supplier.setPhone(dto.phone());
        supplier.setAddress(dto.address());
        return supplier;
    }

    public static List<SupplierDTO> toDTOList(List<Supplier> suppliers) {
        if (suppliers == null) return List.of();
        return suppliers.stream()
                .map(SupplierMapper::toDTO)
                .collect(Collectors.toList());
    }
}
