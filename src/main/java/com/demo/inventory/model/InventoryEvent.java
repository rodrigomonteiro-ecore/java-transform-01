package com.demo.inventory.model;

/**
 * Represents events that can occur on inventory items.
 *
 * Java 11: Uses a plain abstract class hierarchy (base class + subclasses).
 * Java 18 target: Replace with sealed interface + records for each event type.
 */
public abstract class InventoryEvent {

    private final String productId;
    private final long timestamp;

    protected InventoryEvent(String productId, long timestamp) {
        this.productId = productId;
        this.timestamp = timestamp;
    }

    public String getProductId() {
        return productId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    // --- Concrete event types ---

    public static class ProductAdded extends InventoryEvent {
        private final Product product;

        public ProductAdded(Product product, long timestamp) {
            super(product.getId(), timestamp);
            this.product = product;
        }

        public Product getProduct() {
            return product;
        }

        @Override
        public String toString() {
            return "ProductAdded{productId='" + getProductId() + "', timestamp=" + getTimestamp() + "}";
        }
    }

    public static class StockUpdated extends InventoryEvent {
        private final int previousQuantity;
        private final int newQuantity;

        public StockUpdated(String productId, int previousQuantity, int newQuantity, long timestamp) {
            super(productId, timestamp);
            this.previousQuantity = previousQuantity;
            this.newQuantity = newQuantity;
        }

        public int getPreviousQuantity() {
            return previousQuantity;
        }

        public int getNewQuantity() {
            return newQuantity;
        }

        @Override
        public String toString() {
            return "StockUpdated{productId='" + getProductId() + "', " +
                    previousQuantity + " -> " + newQuantity + ", timestamp=" + getTimestamp() + "}";
        }
    }

    public static class ProductRemoved extends InventoryEvent {
        private final String reason;

        public ProductRemoved(String productId, String reason, long timestamp) {
            super(productId, timestamp);
            this.reason = reason;
        }

        public String getReason() {
            return reason;
        }

        @Override
        public String toString() {
            return "ProductRemoved{productId='" + getProductId() + "', reason='" + reason + "', timestamp=" + getTimestamp() + "}";
        }
    }

    public static class PriceChanged extends InventoryEvent {
        private final double oldPrice;
        private final double newPrice;

        public PriceChanged(String productId, double oldPrice, double newPrice, long timestamp) {
            super(productId, timestamp);
            this.oldPrice = oldPrice;
            this.newPrice = newPrice;
        }

        public double getOldPrice() {
            return oldPrice;
        }

        public double getNewPrice() {
            return newPrice;
        }

        @Override
        public String toString() {
            return "PriceChanged{productId='" + getProductId() + "', " +
                    oldPrice + " -> " + newPrice + ", timestamp=" + getTimestamp() + "}";
        }
    }
}
