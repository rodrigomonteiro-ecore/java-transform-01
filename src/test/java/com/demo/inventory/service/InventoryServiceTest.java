package com.demo.inventory.service;

import com.demo.inventory.model.Category;
import com.demo.inventory.model.InventoryEvent;
import com.demo.inventory.model.Product;
import com.demo.inventory.repository.InMemoryInventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InventoryServiceTest {

    private InventoryService service;

    @BeforeEach
    void setUp() {
        service = new InventoryService(new InMemoryInventoryRepository());
    }

    @Test
    void addProduct_shouldStoreProduct() {
        Product p = new Product("P001", "Laptop", 999.00, 10, Category.ELECTRONICS);
        service.addProduct(p);
        assertTrue(service.getProduct("P001").isPresent());
        assertEquals("Laptop", service.getProduct("P001").get().getName());
    }

    @Test
    void addProduct_duplicateId_shouldThrow() {
        Product p = new Product("P001", "Laptop", 999.00, 10, Category.ELECTRONICS);
        service.addProduct(p);
        assertThrows(IllegalArgumentException.class, () -> service.addProduct(p));
    }

    @Test
    void updateStock_shouldUpdateQuantity() {
        service.addProduct(new Product("P001", "Laptop", 999.00, 10, Category.ELECTRONICS));
        Product updated = service.updateStock("P001", 25);
        assertEquals(25, updated.getQuantity());
    }

    @Test
    void updateStock_negativeQuantity_shouldThrow() {
        service.addProduct(new Product("P001", "Laptop", 999.00, 10, Category.ELECTRONICS));
        assertThrows(IllegalArgumentException.class, () -> service.updateStock("P001", -5));
    }

    @Test
    void updateStock_unknownProduct_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> service.updateStock("MISSING", 10));
    }

    @Test
    void updatePrice_shouldUpdatePrice() {
        service.addProduct(new Product("P001", "Laptop", 999.00, 10, Category.ELECTRONICS));
        Product updated = service.updatePrice("P001", 849.99);
        assertEquals(849.99, updated.getPrice(), 0.001);
    }

    @Test
    void removeProduct_shouldDeleteProduct() {
        service.addProduct(new Product("P001", "Laptop", 999.00, 10, Category.ELECTRONICS));
        service.removeProduct("P001", "Discontinued");
        assertFalse(service.getProduct("P001").isPresent());
    }

    @Test
    void removeProduct_unknownProduct_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> service.removeProduct("MISSING", "reason"));
    }

    @Test
    void getOutOfStockProducts_shouldReturnOnlyZeroQuantity() {
        service.addProduct(new Product("P001", "Laptop", 999.00, 5, Category.ELECTRONICS));
        service.addProduct(new Product("P002", "Mouse", 29.99, 0, Category.ELECTRONICS));
        service.addProduct(new Product("P003", "Desk", 499.00, 0, Category.FURNITURE));

        List<Product> outOfStock = service.getOutOfStockProducts();
        assertEquals(2, outOfStock.size());
        assertTrue(outOfStock.stream().allMatch(p -> p.getQuantity() == 0));
    }

    @Test
    void getProductsByCategory_shouldFilterCorrectly() {
        service.addProduct(new Product("P001", "Laptop", 999.00, 5, Category.ELECTRONICS));
        service.addProduct(new Product("P002", "Desk", 499.00, 3, Category.FURNITURE));
        service.addProduct(new Product("P003", "Mouse", 29.99, 10, Category.ELECTRONICS));

        List<Product> electronics = service.getProductsByCategory(Category.ELECTRONICS);
        assertEquals(2, electronics.size());
    }

    @Test
    void eventLog_shouldRecordAllOperations() {
        service.addProduct(new Product("P001", "Laptop", 999.00, 10, Category.ELECTRONICS));
        service.updateStock("P001", 20);
        service.updatePrice("P001", 899.00);
        service.removeProduct("P001", "Sale ended");

        List<InventoryEvent> log = service.getEventLog();
        assertEquals(4, log.size());
        assertInstanceOf(InventoryEvent.ProductAdded.class, log.get(0));
        assertInstanceOf(InventoryEvent.StockUpdated.class, log.get(1));
        assertInstanceOf(InventoryEvent.PriceChanged.class, log.get(2));
        assertInstanceOf(InventoryEvent.ProductRemoved.class, log.get(3));
    }

    @Test
    void describeEvent_productAdded_shouldReturnReadableString() {
        Product p = new Product("P001", "Laptop", 999.00, 10, Category.ELECTRONICS);
        service.addProduct(p);
        InventoryEvent event = service.getEventLog().get(0);
        String description = service.describeEvent(event);
        assertTrue(description.contains("Laptop"));
        assertTrue(description.contains("P001"));
    }

    @Test
    void generateReport_allCategories_shouldContainAllProducts() {
        service.addProduct(new Product("P001", "Laptop", 999.00, 10, Category.ELECTRONICS));
        service.addProduct(new Product("P002", "Desk", 499.00, 3, Category.FURNITURE));
        String report = service.generateReport(null);
        assertTrue(report.contains("Laptop"));
        assertTrue(report.contains("Desk"));
        assertTrue(report.contains("Total products: 2"));
    }

    @Test
    void generateReport_byCategory_shouldContainOnlyMatchingProducts() {
        service.addProduct(new Product("P001", "Laptop", 999.00, 10, Category.ELECTRONICS));
        service.addProduct(new Product("P002", "Desk", 499.00, 3, Category.FURNITURE));
        String report = service.generateReport(Category.ELECTRONICS);
        assertTrue(report.contains("Laptop"));
        assertFalse(report.contains("Desk"));
    }
}
