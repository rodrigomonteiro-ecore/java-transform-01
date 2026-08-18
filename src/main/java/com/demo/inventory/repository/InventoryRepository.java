package com.demo.inventory.repository;

import com.demo.inventory.model.Category;
import com.demo.inventory.model.Product;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for inventory persistence operations.
 */
public interface InventoryRepository {

    void save(Product product);

    Optional<Product> findById(String id);

    List<Product> findAll();

    List<Product> findByCategory(Category category);

    List<Product> findOutOfStock();

    void delete(String id);

    boolean exists(String id);
}
