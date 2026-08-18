package com.demo.inventory.model;

/**
 * Product category enum.
 * Java 18 upgrade: enum can implement interfaces with switch expressions using pattern matching.
 */
public enum Category {
    ELECTRONICS,
    CLOTHING,
    FOOD,
    FURNITURE,
    TOOLS;

    /**
     * Returns a display-friendly label for this category.
     * Java 11: uses if-else chain.
     * Java 18 target: switch expression with arrow syntax.
     */
    public String getDisplayLabel() {
        if (this == ELECTRONICS) {
            return "Electronics & Gadgets";
        } else if (this == CLOTHING) {
            return "Clothing & Apparel";
        } else if (this == FOOD) {
            return "Food & Beverages";
        } else if (this == FURNITURE) {
            return "Furniture & Home";
        } else if (this == TOOLS) {
            return "Tools & Hardware";
        } else {
            return "Unknown Category";
        }
    }
}
