# Inventory Management App — Java 11 → Java 18 Modernization

This project is a Java 11 inventory management application designed as a demo target for **AWS Transform** Java modernization.

## Running the App

**Prerequisites:** JDK 11, Maven 3.6+

```bash
mvn clean test                          # run tests
mvn clean package                       # build the jar
java -jar target/inventory-app-1.0.0.jar  # run the app
```

---

## AWS Transform Modernization Targets

The following patterns were intentionally written in Java 11 style. AWS Transform will detect and upgrade each one.

---

### 1. `Product.java` — POJO → Record

**Java 11:** A traditional class with a constructor, five getters, and manually written `equals`, `hashCode`, and `toString`.

```java
public class Product {
    private final String id;
    private final String name;
    private final double price;
    private final int quantity;
    private final Category category;

    public Product(String id, String name, double price, int quantity, Category category) { ... }

    public String getId() { return id; }
    // ... 4 more getters

    @Override public boolean equals(Object o) { ... }
    @Override public int hashCode() { ... }
    @Override public String toString() { ... }
}
```

**Java 18 (record):** All boilerplate is replaced by a single line declaration. The compiler generates the constructor, accessors, `equals`, `hashCode`, and `toString` automatically.

```java
public record Product(String id, String name, double price, int quantity, Category category) {

    public Product {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id must not be blank");
        if (price < 0)                  throw new IllegalArgumentException("price must not be negative");
        if (quantity < 0)               throw new IllegalArgumentException("quantity must not be negative");
        Objects.requireNonNull(category, "category must not be null");
    }

    public boolean isInStock() { return quantity > 0; }
    public Product withQuantity(int q) { return new Product(id, name, price, q, category); }
    public Product withPrice(double p)  { return new Product(id, name, p, quantity, category); }
}
```

**Impact:** ~60 lines of boilerplate removed. Immutability is enforced by default.

---

### 2. `InventoryEvent.java` — Abstract Class Hierarchy → Sealed Interface + Records

**Java 11:** An abstract base class with four static inner subclasses. Nothing prevents someone from adding an unauthorized subclass outside this file.

```java
public abstract class InventoryEvent {
    protected InventoryEvent(String productId, long timestamp) { ... }

    public static class ProductAdded  extends InventoryEvent { ... }
    public static class StockUpdated  extends InventoryEvent { ... }
    public static class PriceChanged  extends InventoryEvent { ... }
    public static class ProductRemoved extends InventoryEvent { ... }
}
```

**Java 18 (sealed interface + records):** The `sealed` keyword restricts which types may implement the interface. Each event type becomes a `record`, eliminating all remaining boilerplate.

```java
public sealed interface InventoryEvent
    permits InventoryEvent.ProductAdded,
            InventoryEvent.StockUpdated,
            InventoryEvent.PriceChanged,
            InventoryEvent.ProductRemoved {

    String productId();
    long timestamp();

    record ProductAdded(Product product, String productId, long timestamp)
        implements InventoryEvent {}

    record StockUpdated(String productId, int previousQuantity, int newQuantity, long timestamp)
        implements InventoryEvent {}

    record PriceChanged(String productId, double oldPrice, double newPrice, long timestamp)
        implements InventoryEvent {}

    record ProductRemoved(String productId, String reason, long timestamp)
        implements InventoryEvent {}
}
```

**Impact:** Exhaustiveness is now compiler-enforced. Adding a new event type without updating switch expressions becomes a compile error.

---

### 3. `InventoryService.describeEvent()` — instanceof Chain → Pattern Matching

**Java 11:** Each branch requires an `instanceof` check followed by an explicit, redundant cast.

```java
public String describeEvent(InventoryEvent event) {
    if (event instanceof InventoryEvent.ProductAdded) {
        InventoryEvent.ProductAdded added = (InventoryEvent.ProductAdded) event;  // redundant cast
        return "New product added: " + added.getProduct().getName();

    } else if (event instanceof InventoryEvent.StockUpdated) {
        InventoryEvent.StockUpdated updated = (InventoryEvent.StockUpdated) event;
        return "Stock updated for product " + updated.getProductId() + ...;

    } else if (event instanceof InventoryEvent.PriceChanged) {
        InventoryEvent.PriceChanged changed = (InventoryEvent.PriceChanged) event;
        return "Price changed for product " + changed.getProductId() + ...;

    } else if (event instanceof InventoryEvent.ProductRemoved) {
        InventoryEvent.ProductRemoved removed = (InventoryEvent.ProductRemoved) event;
        return "Product removed: " + removed.getProductId() + ...;

    } else {
        return "Unknown event for product: " + event.getProductId();
    }
}
```

**Java 18 (pattern matching switch):** The cast is folded into the pattern. With a `sealed` interface, the compiler verifies all cases are covered — no `default` branch needed.

```java
public String describeEvent(InventoryEvent event) {
    return switch (event) {
        case InventoryEvent.ProductAdded  e -> "New product added: " + e.product().getName();
        case InventoryEvent.StockUpdated  e -> "Stock updated for " + e.productId()
                                               + ": " + e.previousQuantity() + " -> " + e.newQuantity();
        case InventoryEvent.PriceChanged  e -> "Price changed for " + e.productId()
                                               + ": $" + e.oldPrice() + " -> $" + e.newPrice();
        case InventoryEvent.ProductRemoved e -> "Product removed: " + e.productId()
                                               + " (reason: " + e.reason() + ")";
    };
}
```

**Impact:** Eliminates redundant casts. The compiler flags any unhandled event type added in the future.

---

### 4. `InventoryService.generateReport()` — String Concatenation → Text Blocks

**Java 11:** Multi-line output is assembled via `StringBuilder` with repeated `append` calls and escaped newlines.

```java
StringBuilder sb = new StringBuilder();
sb.append("===========================================\n");
sb.append("           INVENTORY REPORT               \n");
sb.append("===========================================\n");
sb.append("Category: ").append(category.getDisplayLabel()).append("\n");
sb.append("Total products: ").append(products.size()).append("\n");
sb.append("-------------------------------------------\n");
```

**Java 18 (text blocks):** The template is expressed as a multi-line string literal. No `StringBuilder`, no `\n`, no `append` chains.

```java
String header = """
        ===========================================
                   INVENTORY REPORT
        ===========================================
        Category: %s
        Total products: %d
        -------------------------------------------
        """.formatted(categoryLabel, products.size());
```

**Impact:** The template is readable at a glance. `String::formatted` handles variable substitution cleanly.

---

### 5. `Category.getDisplayLabel()` — if-else Chain → Switch Expression

**Java 11:** Returns a label using a verbose `if-else if` chain.

```java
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
```

**Java 18 (switch expression):** Arrow syntax makes each case a one-liner. The compiler enforces exhaustiveness over the enum constants.

```java
public String getDisplayLabel() {
    return switch (this) {
        case ELECTRONICS -> "Electronics & Gadgets";
        case CLOTHING    -> "Clothing & Apparel";
        case FOOD        -> "Food & Beverages";
        case FURNITURE   -> "Furniture & Home";
        case TOOLS       -> "Tools & Hardware";
    };
}
```

**Impact:** More concise, no fall-through risk, and the compiler catches any new enum value that lacks a label.

---

## Modernization Summary

| File | Java 11 Pattern | Java 18 Upgrade | Key Benefit |
|---|---|---|---|
| `Product.java` | Verbose POJO | `record` | ~60 lines of boilerplate removed |
| `InventoryEvent.java` | Abstract class hierarchy | `sealed interface` + `record` types | Compiler-enforced exhaustiveness |
| `InventoryService.describeEvent()` | `instanceof` + explicit cast chain | Pattern matching `switch` | No redundant casts, compiler coverage |
| `InventoryService.generateReport()` | `StringBuilder` + `append` | Text blocks + `formatted` | Readable string templates |
| `Category.getDisplayLabel()` | `if-else if` chain | `switch` expression | Concise, exhaustiveness checked |
