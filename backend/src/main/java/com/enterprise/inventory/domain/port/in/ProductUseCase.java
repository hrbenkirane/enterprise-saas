package com.enterprise.inventory.domain.port.in;

import com.enterprise.inventory.application.dto.BatchImportResult;
import com.enterprise.inventory.application.dto.PageResponse;
import com.enterprise.inventory.application.dto.ProductDTO;
import java.util.List;
import java.util.Optional;

public interface ProductUseCase {
    PageResponse<ProductDTO> findAll(int page, int size);
    Optional<ProductDTO> findById(Long id);
    ProductDTO create(ProductDTO productDTO);
    ProductDTO update(Long id, ProductDTO productDTO);
    void delete(Long id);
    List<ProductDTO> searchByName(String name);
    BatchImportResult importBatch(List<ProductDTO> products);
    List<ProductDTO> exportAll();
}
