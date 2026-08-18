package com.demo.inventory.repository;

import com.demo.inventory.model.Category;
import com.demo.inventory.model.Product;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * In-memory implementation of InventoryRepository.
 * Uses a HashMap as the backing store — suitable for demos and testing.
 */
public class InMemoryInventoryRepository implements InventoryRepository {

    private final Map<String, Product> store = new HashMap<>();

    @Override
    public void save(Product product) {
        store.put(product.getId(), product);
    }

    @Override
    public Optional<Product> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public List<Product> findByCategory(Category category) {
        return store.values().stream()
                .filter(p -> p.getCategory() == category)
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> findOutOfStock() {
        return store.values().stream()
                .filter(p -> !p.isInStock())
                .collect(Collectors.toList());
    }

    @Override
    public void delete(String id) {
        store.remove(id);
    }

    @Override
    public boolean exists(String id) {
        return store.containsKey(id);
    }
}
