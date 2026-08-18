package com.demo.inventory;

import com.demo.inventory.model.Category;
import com.demo.inventory.model.InventoryEvent;
import com.demo.inventory.model.Product;
import com.demo.inventory.repository.InMemoryInventoryRepository;
import com.demo.inventory.service.InventoryService;

import java.util.List;

/**
 * Entry point for the Inventory Management demo application.
 *
 * Demonstrates Java 11 patterns that are good candidates for AWS Transform
 * modernization to Java 18:
 *
 *   1. Product POJO  -> record
 *   2. InventoryEvent abstract class hierarchy -> sealed interface + records
 *   3. instanceof chains with explicit casts -> pattern matching instanceof
 *   4. String concatenation for reports -> text blocks
 *   5. Category if-else chain -> switch expressions
 */
public class Main {

    public static void main(String[] args) {
        InMemoryInventoryRepository repository = new InMemoryInventoryRepository();
        InventoryService service = new InventoryService(repository);

        System.out.println("=== Inventory Management Demo (Java 11) ===\n");

        // --- Populate inventory ---
        service.addProduct(new Product("P001", "Laptop Pro 15", 1299.99, 50, Category.ELECTRONICS));
        service.addProduct(new Product("P002", "Wireless Mouse", 29.99, 200, Category.ELECTRONICS));
        service.addProduct(new Product("P003", "Standing Desk", 499.00, 15, Category.FURNITURE));
        service.addProduct(new Product("P004", "Coffee Beans 1kg", 18.50, 0, Category.FOOD));
        service.addProduct(new Product("P005", "Winter Jacket", 89.99, 75, Category.CLOTHING));
        service.addProduct(new Product("P006", "Power Drill", 149.99, 30, Category.TOOLS));

        System.out.println("Loaded " + service.getAllProducts().size() + " products.\n");

        // --- Perform operations ---
        service.updateStock("P004", 100);           // restock coffee beans
        service.updatePrice("P001", 1199.99);       // discount laptop
        service.removeProduct("P006", "Discontinued by supplier");

        // --- Print full report ---
        System.out.println(service.generateReport(null));

        // --- Print electronics report ---
        System.out.println(service.generateReport(Category.ELECTRONICS));

        // --- Out-of-stock check ---
        List<Product> outOfStock = service.getOutOfStockProducts();
        if (outOfStock.isEmpty()) {
            System.out.println("All products are in stock.\n");
        } else {
            System.out.println("Out of stock products:");
            for (Product p : outOfStock) {
                System.out.println("  - " + p.getName() + " (id=" + p.getId() + ")");
            }
            System.out.println();
        }

        // --- Print event log ---
        System.out.println("--- Event Log ---");
        List<InventoryEvent> events = service.getEventLog();
        for (InventoryEvent event : events) {
            System.out.println("  " + service.describeEvent(event));
        }
        System.out.println();

        // --- Category labels (shows if-else chain in Category.getDisplayLabel) ---
        System.out.println("--- Category Labels ---");
        for (Category c : Category.values()) {
            System.out.println("  " + c.name() + " -> " + c.getDisplayLabel());
        }
    }
}
