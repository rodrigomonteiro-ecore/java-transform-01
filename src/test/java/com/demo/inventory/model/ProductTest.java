package com.demo.inventory.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    @Test
    void constructor_validArgs_shouldCreateProduct() {
        Product p = new Product("P001", "Laptop", 999.00, 10, Category.ELECTRONICS);
        assertEquals("P001", p.getId());
        assertEquals("Laptop", p.getName());
        assertEquals(999.00, p.getPrice(), 0.001);
        assertEquals(10, p.getQuantity());
        assertEquals(Category.ELECTRONICS, p.getCategory());
    }

    @Test
    void constructor_blankId_shouldThrow() {
        assertThrows(IllegalArgumentException.class,
                () -> new Product("", "Laptop", 999.00, 10, Category.ELECTRONICS));
    }

    @Test
    void constructor_nullId_shouldThrow() {
        assertThrows(IllegalArgumentException.class,
                () -> new Product(null, "Laptop", 999.00, 10, Category.ELECTRONICS));
    }

    @Test
    void constructor_negativePrice_shouldThrow() {
        assertThrows(IllegalArgumentException.class,
                () -> new Product("P001", "Laptop", -1.00, 10, Category.ELECTRONICS));
    }

    @Test
    void constructor_negativeQuantity_shouldThrow() {
        assertThrows(IllegalArgumentException.class,
                () -> new Product("P001", "Laptop", 999.00, -1, Category.ELECTRONICS));
    }

    @Test
    void isInStock_quantityGreaterThanZero_shouldReturnTrue() {
        Product p = new Product("P001", "Laptop", 999.00, 1, Category.ELECTRONICS);
        assertTrue(p.isInStock());
    }

    @Test
    void isInStock_quantityZero_shouldReturnFalse() {
        Product p = new Product("P001", "Laptop", 999.00, 0, Category.ELECTRONICS);
        assertFalse(p.isInStock());
    }

    @Test
    void withQuantity_shouldReturnNewProductWithUpdatedQuantity() {
        Product original = new Product("P001", "Laptop", 999.00, 10, Category.ELECTRONICS);
        Product modified = original.withQuantity(50);
        assertEquals(50, modified.getQuantity());
        assertEquals(10, original.getQuantity()); // original unchanged
    }

    @Test
    void withPrice_shouldReturnNewProductWithUpdatedPrice() {
        Product original = new Product("P001", "Laptop", 999.00, 10, Category.ELECTRONICS);
        Product modified = original.withPrice(799.00);
        assertEquals(799.00, modified.getPrice(), 0.001);
        assertEquals(999.00, original.getPrice(), 0.001); // original unchanged
    }

    @Test
    void equals_sameData_shouldBeEqual() {
        Product p1 = new Product("P001", "Laptop", 999.00, 10, Category.ELECTRONICS);
        Product p2 = new Product("P001", "Laptop", 999.00, 10, Category.ELECTRONICS);
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
    }

    @Test
    void toString_shouldContainKeyFields() {
        Product p = new Product("P001", "Laptop", 999.00, 10, Category.ELECTRONICS);
        String str = p.toString();
        assertTrue(str.contains("P001"));
        assertTrue(str.contains("Laptop"));
        assertTrue(str.contains("ELECTRONICS"));
    }
}
