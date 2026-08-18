package com.demo.inventory.service;

import com.demo.inventory.model.Category;
import com.demo.inventory.model.InventoryEvent;
import com.demo.inventory.model.Product;
import com.demo.inventory.repository.InventoryRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Core business logic for inventory management.
 *
 * Notable Java 11 patterns targeted for modernization:
 *  - instanceof with manual casts (target: pattern matching instanceof in Java 16+)
 *  - Multi-line string concatenation (target: text blocks in Java 15+)
 *  - Verbose null/type checks (target: pattern matching switch in Java 21)
 */
public class InventoryService {

    private final InventoryRepository repository;
    private final List<InventoryEvent> eventLog;

    public InventoryService(InventoryRepository repository) {
        this.repository = repository;
        this.eventLog = new ArrayList<>();
    }

    /**
     * Adds a new product to the inventory.
     */
    public void addProduct(Product product) {
        if (repository.exists(product.getId())) {
            throw new IllegalArgumentException("Product with id '" + product.getId() + "' already exists");
        }
        repository.save(product);
        eventLog.add(new InventoryEvent.ProductAdded(product, System.currentTimeMillis()));
    }

    /**
     * Updates the stock quantity for a product.
     */
    public Product updateStock(String productId, int newQuantity) {
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Quantity must not be negative");
        }
        Product existing = repository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        Product updated = existing.withQuantity(newQuantity);
        repository.save(updated);

        eventLog.add(new InventoryEvent.StockUpdated(
                productId,
                existing.getQuantity(),
                newQuantity,
                System.currentTimeMillis()));

        return updated;
    }

    /**
     * Updates the price of a product.
     */
    public Product updatePrice(String productId, double newPrice) {
        if (newPrice < 0) {
            throw new IllegalArgumentException("Price must not be negative");
        }
        Product existing = repository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        Product updated = existing.withPrice(newPrice);
        repository.save(updated);

        eventLog.add(new InventoryEvent.PriceChanged(
                productId,
                existing.getPrice(),
                newPrice,
                System.currentTimeMillis()));

        return updated;
    }

    /**
     * Removes a product from the inventory.
     */
    public void removeProduct(String productId, String reason) {
        if (!repository.exists(productId)) {
            throw new IllegalArgumentException("Product not found: " + productId);
        }
        repository.delete(productId);
        eventLog.add(new InventoryEvent.ProductRemoved(productId, reason, System.currentTimeMillis()));
    }

    /**
     * Retrieves a product by its id.
     */
    public Optional<Product> getProduct(String productId) {
        return repository.findById(productId);
    }

    /**
     * Returns all products in the inventory.
     */
    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    /**
     * Returns products filtered by category.
     */
    public List<Product> getProductsByCategory(Category category) {
        return repository.findByCategory(category);
    }

    /**
     * Returns all out-of-stock products.
     */
    public List<Product> getOutOfStockProducts() {
        return repository.findOutOfStock();
    }

    /**
     * Generates a plain-text inventory report.
     *
     * Java 11: Uses string concatenation with + operator across multiple lines.
     * Java 18 target: Text blocks for the report template.
     */
    public String generateReport(Category category) {
        List<Product> products = (category != null)
                ? repository.findByCategory(category)
                : repository.findAll();

        StringBuilder sb = new StringBuilder();
        sb.append("===========================================\n");
        sb.append("           INVENTORY REPORT               \n");
        sb.append("===========================================\n");

        if (category != null) {
            sb.append("Category: ").append(category.getDisplayLabel()).append("\n");
        } else {
            sb.append("Category: All\n");
        }

        sb.append("Total products: ").append(products.size()).append("\n");
        sb.append("-------------------------------------------\n");

        for (Product p : products) {
            sb.append("ID       : ").append(p.getId()).append("\n");
            sb.append("Name     : ").append(p.getName()).append("\n");
            sb.append("Price    : $").append(String.format("%.2f", p.getPrice())).append("\n");
            sb.append("Quantity : ").append(p.getQuantity()).append("\n");
            sb.append("In Stock : ").append(p.isInStock() ? "Yes" : "No").append("\n");
            sb.append("-------------------------------------------\n");
        }

        return sb.toString();
    }

    /**
     * Formats an inventory event into a human-readable description.
     *
     * Java 11: Uses instanceof checks with explicit casts.
     * Java 18 target: Pattern matching instanceof, or switch expression with type patterns.
     */
    public String describeEvent(InventoryEvent event) {
        if (event instanceof InventoryEvent.ProductAdded) {
            InventoryEvent.ProductAdded added = (InventoryEvent.ProductAdded) event;
            return "New product added: " + added.getProduct().getName()
                    + " (id=" + added.getProductId() + ")";

        } else if (event instanceof InventoryEvent.StockUpdated) {
            InventoryEvent.StockUpdated updated = (InventoryEvent.StockUpdated) event;
            return "Stock updated for product " + updated.getProductId()
                    + ": " + updated.getPreviousQuantity() + " -> " + updated.getNewQuantity();

        } else if (event instanceof InventoryEvent.PriceChanged) {
            InventoryEvent.PriceChanged changed = (InventoryEvent.PriceChanged) event;
            return "Price changed for product " + changed.getProductId()
                    + ": $" + String.format("%.2f", changed.getOldPrice())
                    + " -> $" + String.format("%.2f", changed.getNewPrice());

        } else if (event instanceof InventoryEvent.ProductRemoved) {
            InventoryEvent.ProductRemoved removed = (InventoryEvent.ProductRemoved) event;
            return "Product removed: " + removed.getProductId()
                    + " (reason: " + removed.getReason() + ")";

        } else {
            return "Unknown event for product: " + event.getProductId();
        }
    }

    /**
     * Returns a copy of the full event log.
     */
    public List<InventoryEvent> getEventLog() {
        return new ArrayList<>(eventLog);
    }
}
