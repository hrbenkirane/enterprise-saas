package com.enterprise.inventory.domain.port.out;

import com.enterprise.inventory.domain.model.Product;
import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    List<Product> findAll(int offset, int limit);
    long count();
    Optional<Product> findById(Long id);
    Optional<Product> findBySku(String sku);
    List<Product> searchByName(String name);
    Product save(Product product);
    Product update(Product product);
    void deleteById(Long id);
    List<Product> findAll();
    List<Product> findByQuantityLessThan(int threshold);
}
