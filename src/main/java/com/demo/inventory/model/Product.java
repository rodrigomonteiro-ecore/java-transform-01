package com.demo.inventory.model;

import java.util.Objects;

/**
 * Represents a product in the inventory.
 *
 * Java 11: Traditional POJO with manually written equals, hashCode, toString.
 * Java 18 target: Replace with a record — all boilerplate removed automatically.
 */
public class Product {

    private final String id;
    private final String name;
    private final double price;
    private final int quantity;
    private final Category category;

    public Product(String id, String name, double price, int quantity, Category category) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Product id must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name must not be blank");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price must not be negative");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity must not be negative");
        }
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.category = Objects.requireNonNull(category, "Category must not be null");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isInStock() {
        return quantity > 0;
    }

    public Product withQuantity(int newQuantity) {
        return new Product(this.id, this.name, this.price, newQuantity, this.category);
    }

    public Product withPrice(double newPrice) {
        return new Product(this.id, this.name, newPrice, this.quantity, this.category);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product)) return false;
        Product product = (Product) o;
        return Double.compare(product.price, price) == 0
                && quantity == product.quantity
                && Objects.equals(id, product.id)
                && Objects.equals(name, product.name)
                && category == product.category;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, price, quantity, category);
    }

    @Override
    public String toString() {
        return "Product{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                ", category=" + category +
                '}';
    }
}
