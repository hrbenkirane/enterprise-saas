package com.enterprise.inventory.unit;

import com.enterprise.inventory.application.dto.SupplierDTO;
import com.enterprise.inventory.application.usecase.SupplierUseCaseImpl;
import com.enterprise.inventory.domain.model.Supplier;
import com.enterprise.inventory.domain.port.out.SupplierRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupplierUseCaseImplTest {

    @Mock
    private SupplierRepository supplierRepository;

    @InjectMocks
    private SupplierUseCaseImpl supplierUseCase;

    private Supplier sampleSupplier;

    @BeforeEach
    void setUp() {
        sampleSupplier = new Supplier("TechCorp", "John Smith", "john@techcorp.com", "555-0101", "123 St");
        sampleSupplier.setId(1L);
    }

    @Test
    void findAll_shouldReturnAllSuppliers() {
        when(supplierRepository.findAll()).thenReturn(List.of(sampleSupplier));

        List<SupplierDTO> result = supplierUseCase.findAll();

        assertEquals(1, result.size());
        assertEquals("TechCorp", result.get(0).companyName());
    }

    @Test
    void findById_shouldReturnSupplier_whenExists() {
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(sampleSupplier));

        Optional<SupplierDTO> result = supplierUseCase.findById(1L);

        assertTrue(result.isPresent());
        assertEquals("TechCorp", result.get().companyName());
    }

    @Test
    void create_shouldSaveSupplier() {
        when(supplierRepository.findByEmail("john@techcorp.com")).thenReturn(Optional.empty());
        when(supplierRepository.save(any())).thenReturn(sampleSupplier);

        SupplierDTO dto = new SupplierDTO(null, "TechCorp", "John Smith", "john@techcorp.com", "555-0101", "123 St", 0);
        SupplierDTO result = supplierUseCase.create(dto);

        assertNotNull(result);
        assertEquals("TechCorp", result.companyName());
    }

    @Test
    void create_shouldThrow_whenEmailAlreadyExists() {
        when(supplierRepository.findByEmail("john@techcorp.com")).thenReturn(Optional.of(sampleSupplier));

        SupplierDTO dto = new SupplierDTO(null, "NewCorp", "Jane", "john@techcorp.com", "555-0102", "456 St", 0);
        assertThrows(IllegalArgumentException.class, () -> supplierUseCase.create(dto));
    }

    @Test
    void update_shouldUpdateSupplier() {
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(sampleSupplier));
        when(supplierRepository.update(any())).thenReturn(sampleSupplier);

        SupplierDTO dto = new SupplierDTO(1L, "Updated", "Jane", "jane@corp.com", "555-0102", "789 St", 0);
        SupplierDTO result = supplierUseCase.update(1L, dto);

        assertNotNull(result);
        verify(supplierRepository).update(any());
    }

    @Test
    void delete_shouldRemoveSupplier_whenNoProducts() {
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(sampleSupplier));
        when(supplierRepository.countProductsBySupplier(1L)).thenReturn(0L);

        supplierUseCase.delete(1L);

        verify(supplierRepository).deleteById(1L);
    }

    @Test
    void delete_shouldThrow_whenSupplierHasProducts() {
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(sampleSupplier));
        when(supplierRepository.countProductsBySupplier(1L)).thenReturn(3L);

        assertThrows(IllegalStateException.class, () -> supplierUseCase.delete(1L));
    }
}
