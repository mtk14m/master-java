# Chapitre 11 : Persistance & Bases de données

## 🎯 Objectifs d'apprentissage

À la fin de ce chapitre, vous serez capable de :
- Maîtriser JPA/Hibernate et les requêtes optimisées
- Comprendre les relations entre entités et la gestion des performances
- Utiliser les migrations avec Flyway
- Implémenter des stratégies de cache et d'optimisation
- Concevoir des schémas de base de données robustes

## 📚 Table des matières

1. [JPA/Hibernate moderne](#jpahibernate-moderne)
2. [Relations entre entités](#relations-entre-entités)
3. [Requêtes optimisées](#requêtes-optimisées)
4. [Migrations avec Flyway](#migrations-avec-flyway)
5. [Cache et optimisations](#cache-et-optimisations)
6. [Système de gestion produit/commande](#système-de-gestion-produitcommande)
7. [Exercices pratiques](#exercices-pratiques)
8. [Quiz de validation](#quiz-de-validation)
9. [Résumé du chapitre](#résumé-du-chapitre)

---

## JPA/Hibernate moderne

### 🔍 Explication théorique : Qu'est-ce que JPA ?

**JPA** (Java Persistence API) est une spécification pour la persistance des objets Java :

**Objectif** : Mapper les objets Java vers des tables de base de données
**Hibernate** : Implémentation de référence de JPA
**Avantages** : ORM automatique, requêtes orientées objet, gestion des transactions

### Entités JPA modernes

```java
/**
 * Entité Product moderne avec JPA/Hibernate.
 */
@Entity
@Table(name = "products", indexes = {
    @Index(name = "idx_product_name", columnList = "name"),
    @Index(name = "idx_product_category", columnList = "category_id"),
    @Index(name = "idx_product_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class Product extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 255)
    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 255, message = "Product name must be between 2 and 255 characters")
    private String name;
    
    @Column(length = 1000)
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;
    
    @Column(nullable = false, precision = 10, scale = 2)
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be positive")
    @Digits(integer = 8, fraction = 2, message = "Price must have at most 8 integer digits and 2 decimal places")
    private BigDecimal price;
    
    @Column(nullable = false)
    @Min(value = 0, message = "Stock quantity must be non-negative")
    private Integer stockQuantity;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ProductStatus status = ProductStatus.ACTIVE;
    
    @Column(length = 50)
    private String sku;
    
    @Column(length = 100)
    private String brand;
    
    @Column(length = 50)
    private String color;
    
    @Column(length = 20)
    private String size;
    
    @Column(precision = 5, scale = 2)
    private BigDecimal weight;
    
    @Column(length = 20)
    private String dimensions;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", foreignKey = @ForeignKey(name = "fk_product_category"))
    private Category category;
    
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProductImage> images = new ArrayList<>();
    
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProductReview> reviews = new ArrayList<>();
    
    @OneToMany(mappedBy = "product")
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();
    
    @ElementCollection
    @CollectionTable(name = "product_tags", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "tag")
    @Builder.Default
    private Set<String> tags = new HashSet<>();
    
    @ElementCollection
    @CollectionTable(name = "product_attributes", joinColumns = @JoinColumn(name = "product_id"))
    @MapKeyColumn(name = "attribute_name")
    @Column(name = "attribute_value")
    @Builder.Default
    private Map<String, String> attributes = new HashMap<>();
    
    // Méthodes métier
    public boolean isInStock() {
        return stockQuantity > 0 && status == ProductStatus.ACTIVE;
    }
    
    public boolean isLowStock(int threshold) {
        return stockQuantity <= threshold;
    }
    
    public void reduceStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (stockQuantity < quantity) {
            throw new InsufficientStockException("Insufficient stock");
        }
        stockQuantity -= quantity;
    }
    
    public void increaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        stockQuantity += quantity;
    }
    
    public void addImage(ProductImage image) {
        images.add(image);
        image.setProduct(this);
    }
    
    public void removeImage(ProductImage image) {
        images.remove(image);
        image.setProduct(null);
    }
    
    public void addReview(ProductReview review) {
        reviews.add(review);
        review.setProduct(this);
    }
    
    public void removeReview(ProductReview review) {
        reviews.remove(review);
        review.setProduct(null);
    }
    
    public double getAverageRating() {
        return reviews.stream()
            .mapToDouble(ProductReview::getRating)
            .average()
            .orElse(0.0);
    }
    
    public int getReviewCount() {
        return reviews.size();
    }
}

/**
 * Entité de base avec audit.
 */
@MappedSuperclass
@Data
@EqualsAndHashCode
public abstract class BaseEntity {
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Version
    @Column(name = "version")
    private Long version;
    
    @Column(name = "created_by", length = 100)
    private String createdBy;
    
    @Column(name = "updated_by", length = 100)
    private String updatedBy;
}

/**
 * Entité Category.
 */
@Entity
@Table(name = "categories", indexes = {
    @Index(name = "idx_category_name", columnList = "name"),
    @Index(name = "idx_category_parent", columnList = "parent_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class Category extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    @NotBlank(message = "Category name is required")
    @Size(min = 2, max = 100, message = "Category name must be between 2 and 100 characters")
    private String name;
    
    @Column(length = 500)
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
    
    @Column(length = 50)
    private String slug;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", foreignKey = @ForeignKey(name = "fk_category_parent"))
    private Category parent;
    
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Category> children = new ArrayList<>();
    
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Product> products = new ArrayList<>();
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;
    
    @Column(name = "sort_order")
    private Integer sortOrder;
    
    // Méthodes métier
    public void addChild(Category child) {
        children.add(child);
        child.setParent(this);
    }
    
    public void removeChild(Category child) {
        children.remove(child);
        child.setParent(null);
    }
    
    public boolean isRoot() {
        return parent == null;
    }
    
    public boolean hasChildren() {
        return !children.isEmpty();
    }
    
    public List<Category> getAllDescendants() {
        List<Category> descendants = new ArrayList<>();
        for (Category child : children) {
            descendants.add(child);
            descendants.addAll(child.getAllDescendants());
        }
        return descendants;
    }
}
```

### Enums et types personnalisés

```java
/**
 * Enums pour les entités.
 */
public enum ProductStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    DISCONTINUED("Discontinued"),
    OUT_OF_STOCK("Out of Stock");
    
    private final String displayName;
    
    ProductStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}

public enum OrderStatus {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    PROCESSING("Processing"),
    SHIPPED("Shipped"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled"),
    REFUNDED("Refunded");
    
    private final String displayName;
    
    OrderStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}

public enum PaymentStatus {
    PENDING("Pending"),
    PROCESSING("Processing"),
    COMPLETED("Completed"),
    FAILED("Failed"),
    REFUNDED("Refunded");
    
    private final String displayName;
    
    PaymentStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}

/**
 * Type personnalisé pour les montants monétaires.
 */
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Money {
    
    @Column(nullable = false, precision = 10, scale = 2)
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal amount;
    
    @Column(nullable = false, length = 3)
    @NotBlank
    @Size(min = 3, max = 3)
    private String currency;
    
    public Money(BigDecimal amount, String currency) {
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.currency = currency;
    }
    
    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Cannot add different currencies");
        }
        return new Money(this.amount.add(other.amount), this.currency);
    }
    
    public Money subtract(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Cannot subtract different currencies");
        }
        return new Money(this.amount.subtract(other.amount), this.currency);
    }
    
    public Money multiply(BigDecimal factor) {
        return new Money(this.amount.multiply(factor), this.currency);
    }
}
```

---

## Relations entre entités

### 🔍 Explication théorique : Types de relations JPA

JPA définit plusieurs types de relations entre entités :

**@OneToOne** : Relation 1:1 (ex: User ↔ Profile)
**@OneToMany** : Relation 1:N (ex: Order → OrderItems)
**@ManyToOne** : Relation N:1 (ex: OrderItem → Product)
**@ManyToMany** : Relation N:N (ex: Student ↔ Course)

### Relations complexes avec JPA

```java
/**
 * Entité Order avec relations complexes.
 */
@Entity
@Table(name = "orders", indexes = {
    @Index(name = "idx_order_customer", columnList = "customer_id"),
    @Index(name = "idx_order_status", columnList = "status"),
    @Index(name = "idx_order_date", columnList = "order_date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class Order extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 50)
    @NotBlank
    private String orderNumber;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false, foreignKey = @ForeignKey(name = "fk_order_customer"))
    private Customer customer;
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();
    
    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private OrderShipping shipping;
    
    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private OrderPayment payment;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;
    
    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;
    
    @Column(name = "shipped_date")
    private LocalDateTime shippedDate;
    
    @Column(name = "delivered_date")
    private LocalDateTime deliveredDate;
    
    @Embedded
    private Money totalAmount;
    
    @Embedded
    private Money taxAmount;
    
    @Embedded
    private Money shippingCost;
    
    @Column(length = 500)
    private String notes;
    
    @Column(length = 1000)
    private String specialInstructions;
    
    // Méthodes métier
    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
        recalculateTotal();
    }
    
    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
        recalculateTotal();
    }
    
    public void recalculateTotal() {
        BigDecimal subtotal = items.stream()
            .map(OrderItem::getTotalPrice)
            .map(Money::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal tax = subtotal.multiply(new BigDecimal("0.1")); // 10% tax
        BigDecimal shipping = calculateShippingCost();
        
        this.totalAmount = new Money(subtotal.add(tax).add(shipping), "USD");
        this.taxAmount = new Money(tax, "USD");
        this.shippingCost = new Money(shipping, "USD");
    }
    
    private BigDecimal calculateShippingCost() {
        // Logique de calcul des frais de port
        return new BigDecimal("10.00");
    }
    
    public boolean canBeCancelled() {
        return status == OrderStatus.PENDING || status == OrderStatus.CONFIRMED;
    }
    
    public boolean canBeShipped() {
        return status == OrderStatus.CONFIRMED && payment != null && 
               payment.getStatus() == PaymentStatus.COMPLETED;
    }
    
    public void confirm() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Only pending orders can be confirmed");
        }
        status = OrderStatus.CONFIRMED;
    }
    
    public void ship() {
        if (!canBeShipped()) {
            throw new IllegalStateException("Order cannot be shipped");
        }
        status = OrderStatus.SHIPPED;
        shippedDate = LocalDateTime.now();
    }
    
    public void deliver() {
        if (status != OrderStatus.SHIPPED) {
            throw new IllegalStateException("Only shipped orders can be delivered");
        }
        status = OrderStatus.DELIVERED;
        deliveredDate = LocalDateTime.now();
    }
    
    public void cancel() {
        if (!canBeCancelled()) {
            throw new IllegalStateException("Order cannot be cancelled");
        }
        status = OrderStatus.CANCELLED;
        
        // Restaurer le stock des produits
        items.forEach(item -> {
            item.getProduct().increaseStock(item.getQuantity());
        });
    }
}

/**
 * Entité OrderItem.
 */
@Entity
@Table(name = "order_items", indexes = {
    @Index(name = "idx_order_item_order", columnList = "order_id"),
    @Index(name = "idx_order_item_product", columnList = "product_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class OrderItem extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, foreignKey = @ForeignKey(name = "fk_order_item_order"))
    private Order order;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false, foreignKey = @ForeignKey(name = "fk_order_item_product"))
    private Product product;
    
    @Column(nullable = false)
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;
    
    @Embedded
    private Money unitPrice;
    
    @Embedded
    private Money totalPrice;
    
    @Column(length = 200)
    private String productName; // Snapshot du nom au moment de la commande
    
    @Column(length = 1000)
    private String productDescription; // Snapshot de la description
    
    @PrePersist
    @PreUpdate
    public void calculateTotalPrice() {
        if (unitPrice != null && quantity != null) {
            this.totalPrice = unitPrice.multiply(new BigDecimal(quantity));
        }
    }
    
    @PrePersist
    public void snapshotProductDetails() {
        if (product != null) {
            this.productName = product.getName();
            this.productDescription = product.getDescription();
        }
    }
}

/**
 * Entité Customer.
 */
@Entity
@Table(name = "customers", indexes = {
    @Index(name = "idx_customer_email", columnList = "email"),
    @Index(name = "idx_customer_phone", columnList = "phone")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class Customer extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 100, message = "First name must be between 2 and 100 characters")
    private String firstName;
    
    @Column(nullable = false, length = 100)
    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 100, message = "Last name must be between 2 and 100 characters")
    private String lastName;
    
    @Column(nullable = false, unique = true, length = 255)
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;
    
    @Column(length = 20)
    private String phone;
    
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CustomerAddress> addresses = new ArrayList<>();
    
    @OneToMany(mappedBy = "customer")
    @Builder.Default
    private List<Order> orders = new ArrayList<>();
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;
    
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Gender gender;
    
    // Méthodes métier
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    public void addAddress(CustomerAddress address) {
        addresses.add(address);
        address.setCustomer(this);
    }
    
    public void removeAddress(CustomerAddress address) {
        addresses.remove(address);
        address.setCustomer(null);
    }
    
    public Optional<CustomerAddress> getDefaultAddress() {
        return addresses.stream()
            .filter(CustomerAddress::isDefault)
            .findFirst();
    }
    
    public long getTotalOrders() {
        return orders.size();
    }
    
    public BigDecimal getTotalSpent() {
        return orders.stream()
            .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
            .map(Order::getTotalAmount)
            .map(Money::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

public enum Gender {
    MALE, FEMALE, OTHER
}
```

---

## Requêtes optimisées

### Repository avec requêtes optimisées

```java
/**
 * Repository Product avec requêtes optimisées.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    
    /**
     * Requêtes de base optimisées.
     */
    @Query("SELECT p FROM Product p WHERE p.status = :status")
    List<Product> findByStatus(@Param("status") ProductStatus status);
    
    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId AND p.status = 'ACTIVE'")
    List<Product> findByCategoryIdAndActive(@Param("categoryId") Long categoryId);
    
    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice")
    List<Product> findByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);
    
    /**
     * Requêtes avec jointures optimisées.
     */
    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category LEFT JOIN FETCH p.images WHERE p.id = :id")
    Optional<Product> findByIdWithCategoryAndImages(@Param("id") Long id);
    
    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.reviews WHERE p.id = :id")
    Optional<Product> findByIdWithReviews(@Param("id") Long id);
    
    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category c LEFT JOIN FETCH p.images i WHERE p.status = 'ACTIVE'")
    List<Product> findAllActiveWithCategoryAndImages();
    
    /**
     * Requêtes avec pagination et tri.
     */
    @Query("SELECT p FROM Product p WHERE p.status = 'ACTIVE' ORDER BY p.name ASC")
    Page<Product> findAllActiveOrderByName(Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId ORDER BY p.price ASC")
    Page<Product> findByCategoryIdOrderByPrice(@Param("categoryId") Long categoryId, Pageable pageable);
    
    /**
     * Requêtes de recherche.
     */
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Product> searchByNameOrDescription(@Param("query") String query);
    
    @Query("SELECT p FROM Product p WHERE p.name LIKE %:name% AND p.price BETWEEN :minPrice AND :maxPrice")
    List<Product> searchByNameAndPriceRange(@Param("name") String name, @Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);
    
    /**
     * Requêtes avec agrégations.
     */
    @Query("SELECT COUNT(p) FROM Product p WHERE p.status = :status")
    long countByStatus(@Param("status") ProductStatus status);
    
    @Query("SELECT AVG(p.price) FROM Product p WHERE p.category.id = :categoryId")
    BigDecimal getAveragePriceByCategory(@Param("categoryId") Long categoryId);
    
    @Query("SELECT p.category.name, COUNT(p) FROM Product p GROUP BY p.category.name")
    List<Object[]> getProductCountByCategory();
    
    /**
     * Requêtes natives optimisées.
     */
    @Query(value = "SELECT p.* FROM products p WHERE p.status = 'ACTIVE' AND p.stock_quantity > 0 ORDER BY p.created_at DESC LIMIT :limit", nativeQuery = true)
    List<Product> findRecentActiveProducts(@Param("limit") int limit);
    
    @Query(value = "SELECT p.*, AVG(pr.rating) as avg_rating FROM products p LEFT JOIN product_reviews pr ON p.id = pr.product_id WHERE p.status = 'ACTIVE' GROUP BY p.id HAVING avg_rating >= :minRating ORDER BY avg_rating DESC", nativeQuery = true)
    List<Product> findTopRatedProducts(@Param("minRating") double minRating);
    
    /**
     * Requêtes avec spécifications.
     */
    default List<Product> findProductsByCriteria(String name, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, ProductStatus status) {
        return findAll(ProductSpecifications.byCriteria(name, categoryId, minPrice, maxPrice, status));
    }
    
    default Page<Product> findProductsByCriteria(String name, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, ProductStatus status, Pageable pageable) {
        return findAll(ProductSpecifications.byCriteria(name, categoryId, minPrice, maxPrice, status), pageable);
    }
    
    /**
     * Requêtes de mise à jour en lot.
     */
    @Modifying
    @Query("UPDATE Product p SET p.stockQuantity = p.stockQuantity - :quantity WHERE p.id = :id AND p.stockQuantity >= :quantity")
    int reduceStock(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    @Modifying
    @Query("UPDATE Product p SET p.status = :status WHERE p.id IN :ids")
    int updateStatusByIds(@Param("ids") List<Long> ids, @Param("status") ProductStatus status);
    
    /**
     * Requêtes de suppression en lot.
     */
    @Modifying
    @Query("DELETE FROM Product p WHERE p.status = :status AND p.createdAt < :cutoffDate")
    int deleteInactiveProductsBefore(@Param("status") ProductStatus status, @Param("cutoffDate") LocalDateTime cutoffDate);
}
```

### Spécifications pour requêtes complexes

```java
/**
 * Spécifications pour des requêtes complexes sur les produits.
 */
public class ProductSpecifications {
    
    public static Specification<Product> byCriteria(String name, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, ProductStatus status) {
        return Specification.where(hasName(name))
            .and(hasCategory(categoryId))
            .and(hasMinPrice(minPrice))
            .and(hasMaxPrice(maxPrice))
            .and(hasStatus(status));
    }
    
    public static Specification<Product> hasName(String name) {
        return (root, query, criteriaBuilder) -> {
            if (name == null || name.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("name")),
                "%" + name.toLowerCase() + "%"
            );
        };
    }
    
    public static Specification<Product> hasCategory(Long categoryId) {
        return (root, query, criteriaBuilder) -> {
            if (categoryId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("category").get("id"), categoryId);
        };
    }
    
    public static Specification<Product> hasMinPrice(BigDecimal minPrice) {
        return (root, query, criteriaBuilder) -> {
            if (minPrice == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.greaterThanOrEqualTo(root.get("price"), minPrice);
        };
    }
    
    public static Specification<Product> hasMaxPrice(BigDecimal maxPrice) {
        return (root, query, criteriaBuilder) -> {
            if (maxPrice == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.lessThanOrEqualTo(root.get("price"), maxPrice);
        };
    }
    
    public static Specification<Product> hasStatus(ProductStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }
    
    public static Specification<Product> isInStock() {
        return (root, query, criteriaBuilder) -> {
            return criteriaBuilder.and(
                criteriaBuilder.greaterThan(root.get("stockQuantity"), 0),
                criteriaBuilder.equal(root.get("status"), ProductStatus.ACTIVE)
            );
        };
    }
    
    public static Specification<Product> hasLowStock(Integer threshold) {
        return (root, query, criteriaBuilder) -> {
            if (threshold == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.lessThanOrEqualTo(root.get("stockQuantity"), threshold);
        };
    }
    
    public static Specification<Product> createdAfter(LocalDateTime date) {
        return (root, query, criteriaBuilder) -> {
            if (date == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.greaterThan(root.get("createdAt"), date);
        };
    }
    
    public static Specification<Product> hasTag(String tag) {
        return (root, query, criteriaBuilder) -> {
            if (tag == null || tag.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.isMember(tag, root.get("tags"));
        };
    }
    
    public static Specification<Product> hasAttribute(String attributeName, String attributeValue) {
        return (root, query, criteriaBuilder) -> {
            if (attributeName == null || attributeValue == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(
                root.get("attributes").get(attributeName),
                attributeValue
            );
        };
    }
}
```

### Repository Order avec requêtes optimisées

```java
/**
 * Repository Order avec requêtes optimisées.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {
    
    /**
     * Requêtes de base optimisées.
     */
    @Query("SELECT o FROM Order o WHERE o.customer.id = :customerId ORDER BY o.orderDate DESC")
    List<Order> findByCustomerIdOrderByOrderDateDesc(@Param("customerId") Long customerId);
    
    @Query("SELECT o FROM Order o WHERE o.status = :status ORDER BY o.orderDate ASC")
    List<Order> findByStatusOrderByOrderDateAsc(@Param("status") OrderStatus status);
    
    @Query("SELECT o FROM Order o WHERE o.orderDate BETWEEN :startDate AND :endDate")
    List<Order> findByOrderDateBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    /**
     * Requêtes avec jointures optimisées.
     */
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.customer LEFT JOIN FETCH o.items WHERE o.id = :id")
    Optional<Order> findByIdWithCustomerAndItems(@Param("id") Long id);
    
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.product WHERE o.id = :id")
    Optional<Order> findByIdWithItemsAndProducts(@Param("id") Long id);
    
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.shipping LEFT JOIN FETCH o.payment WHERE o.id = :id")
    Optional<Order> findByIdWithShippingAndPayment(@Param("id") Long id);
    
    /**
     * Requêtes avec pagination.
     */
    @Query("SELECT o FROM Order o WHERE o.customer.id = :customerId ORDER BY o.orderDate DESC")
    Page<Order> findByCustomerIdOrderByOrderDateDesc(@Param("customerId") Long customerId, Pageable pageable);
    
    @Query("SELECT o FROM Order o WHERE o.status = :status ORDER BY o.orderDate ASC")
    Page<Order> findByStatusOrderByOrderDateAsc(@Param("status") OrderStatus status, Pageable pageable);
    
    /**
     * Requêtes d'agrégation.
     */
    @Query("SELECT COUNT(o) FROM Order o WHERE o.customer.id = :customerId")
    long countByCustomerId(@Param("customerId") Long customerId);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status")
    long countByStatus(@Param("status") OrderStatus status);
    
    @Query("SELECT SUM(o.totalAmount.amount) FROM Order o WHERE o.customer.id = :customerId AND o.status = 'DELIVERED'")
    BigDecimal getTotalSpentByCustomer(@Param("customerId") Long customerId);
    
    @Query("SELECT o.status, COUNT(o) FROM Order o GROUP BY o.status")
    List<Object[]> getOrderCountByStatus();
    
    /**
     * Requêtes natives optimisées.
     */
    @Query(value = "SELECT o.* FROM orders o WHERE o.status = 'PENDING' AND o.order_date < :cutoffDate ORDER BY o.order_date ASC", nativeQuery = true)
    List<Order> findPendingOrdersBefore(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    @Query(value = "SELECT o.*, SUM(oi.quantity * oi.unit_price) as total FROM orders o JOIN order_items oi ON o.id = oi.order_id WHERE o.status = 'DELIVERED' GROUP BY o.id ORDER BY total DESC LIMIT :limit", nativeQuery = true)
    List<Order> findTopOrdersByValue(@Param("limit") int limit);
    
    /**
     * Requêtes de mise à jour en lot.
     */
    @Modifying
    @Query("UPDATE Order o SET o.status = :status WHERE o.id IN :ids")
    int updateStatusByIds(@Param("ids") List<Long> ids, @Param("status") OrderStatus status);
    
    @Modifying
    @Query("UPDATE Order o SET o.status = 'CANCELLED' WHERE o.status = 'PENDING' AND o.orderDate < :cutoffDate")
    int cancelPendingOrdersBefore(@Param("cutoffDate") LocalDateTime cutoffDate);
}
```

---

## Migrations avec Flyway

### Configuration Flyway

```java
/**
 * Configuration Flyway pour les migrations.
 */
@Configuration
@EnableTransactionManagement
public class FlywayConfiguration {
    
    @Bean
    @ConfigurationProperties("spring.flyway")
    public Flyway flyway(DataSource dataSource) {
        Flyway flyway = Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration")
            .baselineOnMigrate(true)
            .validateOnMigrate(true)
            .load();
        
        flyway.migrate();
        return flyway;
    }
}
```

### Scripts de migration

```sql
-- V1__Create_categories_table.sql
CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    slug VARCHAR(50),
    parent_id BIGINT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    
    CONSTRAINT fk_category_parent FOREIGN KEY (parent_id) REFERENCES categories(id)
);

CREATE INDEX idx_category_name ON categories(name);
CREATE INDEX idx_category_parent ON categories(parent_id);
CREATE INDEX idx_category_slug ON categories(slug);

-- V2__Create_products_table.sql
CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    price DECIMAL(10,2) NOT NULL,
    stock_quantity INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    sku VARCHAR(50),
    brand VARCHAR(100),
    color VARCHAR(50),
    size VARCHAR(20),
    weight DECIMAL(5,2),
    dimensions VARCHAR(20),
    category_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES categories(id),
    CONSTRAINT chk_product_price CHECK (price > 0),
    CONSTRAINT chk_product_stock CHECK (stock_quantity >= 0)
);

CREATE INDEX idx_product_name ON products(name);
CREATE INDEX idx_product_category ON products(category_id);
CREATE INDEX idx_product_status ON products(status);
CREATE INDEX idx_product_sku ON products(sku);
CREATE INDEX idx_product_price ON products(price);

-- V3__Create_product_tags_table.sql
CREATE TABLE product_tags (
    product_id BIGINT NOT NULL,
    tag VARCHAR(100) NOT NULL,
    
    CONSTRAINT fk_product_tags_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    CONSTRAINT pk_product_tags PRIMARY KEY (product_id, tag)
);

-- V4__Create_product_attributes_table.sql
CREATE TABLE product_attributes (
    product_id BIGINT NOT NULL,
    attribute_name VARCHAR(100) NOT NULL,
    attribute_value VARCHAR(500) NOT NULL,
    
    CONSTRAINT fk_product_attributes_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    CONSTRAINT pk_product_attributes PRIMARY KEY (product_id, attribute_name)
);

-- V5__Create_customers_table.sql
CREATE TABLE customers (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(20),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    date_of_birth DATE,
    gender VARCHAR(10),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    created_by VARCHAR(100),
    updated_by VARCHAR(100)
);

CREATE INDEX idx_customer_email ON customers(email);
CREATE INDEX idx_customer_phone ON customers(phone);
CREATE INDEX idx_customer_name ON customers(first_name, last_name);

-- V6__Create_customer_addresses_table.sql
CREATE TABLE customer_addresses (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    street VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100),
    postal_code VARCHAR(20),
    country VARCHAR(100) NOT NULL,
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    address_type VARCHAR(20) NOT NULL DEFAULT 'SHIPPING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    
    CONSTRAINT fk_customer_addresses_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
);

CREATE INDEX idx_customer_addresses_customer ON customer_addresses(customer_id);
CREATE INDEX idx_customer_addresses_default ON customer_addresses(customer_id, is_default);

-- V7__Create_orders_table.sql
CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    order_number VARCHAR(50) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    order_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    shipped_date TIMESTAMP,
    delivered_date TIMESTAMP,
    total_amount DECIMAL(10,2) NOT NULL,
    tax_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
    shipping_cost DECIMAL(10,2) NOT NULL DEFAULT 0,
    notes VARCHAR(500),
    special_instructions VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
    CONSTRAINT chk_orders_total_amount CHECK (total_amount >= 0),
    CONSTRAINT chk_orders_tax_amount CHECK (tax_amount >= 0),
    CONSTRAINT chk_orders_shipping_cost CHECK (shipping_cost >= 0)
);

CREATE INDEX idx_orders_customer ON orders(customer_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_date ON orders(order_date);
CREATE INDEX idx_orders_number ON orders(order_number);

-- V8__Create_order_items_table.sql
CREATE TABLE order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INTEGER NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    product_name VARCHAR(255),
    product_description VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_order_items_product FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT chk_order_items_quantity CHECK (quantity > 0),
    CONSTRAINT chk_order_items_unit_price CHECK (unit_price > 0),
    CONSTRAINT chk_order_items_total_price CHECK (total_price > 0)
);

CREATE INDEX idx_order_items_order ON order_items(order_id);
CREATE INDEX idx_order_items_product ON order_items(product_id);

-- V9__Create_product_images_table.sql
CREATE TABLE product_images (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    alt_text VARCHAR(255),
    sort_order INTEGER NOT NULL DEFAULT 0,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_product_images_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE INDEX idx_product_images_product ON product_images(product_id);
CREATE INDEX idx_product_images_primary ON product_images(product_id, is_primary);

-- V10__Create_product_reviews_table.sql
CREATE TABLE product_reviews (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    rating INTEGER NOT NULL,
    title VARCHAR(255),
    comment TEXT,
    is_verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_product_reviews_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    CONSTRAINT fk_product_reviews_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
    CONSTRAINT chk_product_reviews_rating CHECK (rating >= 1 AND rating <= 5)
);

CREATE INDEX idx_product_reviews_product ON product_reviews(product_id);
CREATE INDEX idx_product_reviews_customer ON product_reviews(customer_id);
CREATE INDEX idx_product_reviews_rating ON product_reviews(rating);

-- V11__Add_constraints_and_indexes.sql
-- Contraintes supplémentaires
ALTER TABLE products ADD CONSTRAINT chk_product_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'DISCONTINUED', 'OUT_OF_STOCK'));
ALTER TABLE orders ADD CONSTRAINT chk_order_status CHECK (status IN ('PENDING', 'CONFIRMED', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED', 'REFUNDED'));
ALTER TABLE customers ADD CONSTRAINT chk_customer_gender CHECK (gender IN ('MALE', 'FEMALE', 'OTHER'));

-- Index composites pour les requêtes fréquentes
CREATE INDEX idx_products_category_status ON products(category_id, status);
CREATE INDEX idx_products_price_status ON products(price, status);
CREATE INDEX idx_orders_customer_status ON orders(customer_id, status);
CREATE INDEX idx_orders_date_status ON orders(order_date, status);

-- V12__Add_triggers_for_updated_at.sql
-- Fonction pour mettre à jour updated_at
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Triggers pour updated_at
CREATE TRIGGER update_categories_updated_at BEFORE UPDATE ON categories FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_products_updated_at BEFORE UPDATE ON products FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_customers_updated_at BEFORE UPDATE ON customers FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_orders_updated_at BEFORE UPDATE ON orders FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_order_items_updated_at BEFORE UPDATE ON order_items FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
```

---

## Cache et optimisations

### Configuration du cache avec Hibernate

```java
/**
 * Configuration du cache avec Hibernate.
 */
@Configuration
@EnableCaching
public class CacheConfiguration {
    
    /**
     * Configuration du cache de second niveau Hibernate.
     */
    @Bean
    public CacheManager hibernateCacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(Duration.ofMinutes(30))
            .recordStats());
        return cacheManager;
    }
    
    /**
     * Configuration du cache d'application.
     */
    @Bean
    public CacheManager applicationCacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
            .maximumSize(500)
            .expireAfterWrite(Duration.ofMinutes(15))
            .recordStats());
        return cacheManager;
    }
}
```

### Entités avec cache

```java
/**
 * Entité Product avec configuration de cache.
 */
@Entity
@Table(name = "products")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE, region = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class Product extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 255)
    private String name;
    
    @Column(length = 1000)
    private String description;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    @Column(nullable = false)
    private Integer stockQuantity;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ProductStatus status = ProductStatus.ACTIVE;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    private Category category;
    
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @Builder.Default
    private List<ProductImage> images = new ArrayList<>();
    
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @Builder.Default
    private List<ProductReview> reviews = new ArrayList<>();
    
    // Méthodes métier avec cache
    @Cacheable(value = "products", key = "#id")
    public Optional<Product> findById(Long id) {
        // Implémentation avec cache
        return Optional.empty();
    }
    
    @CacheEvict(value = "products", key = "#id")
    public void evictFromCache(Long id) {
        // Éviction du cache
    }
    
    @CachePut(value = "products", key = "#product.id")
    public Product updateProduct(Product product) {
        // Mise à jour avec cache
        return product;
    }
}
```

### Service avec optimisations

```java
/**
 * Service Product avec optimisations de performance.
 */
@Service
@Transactional(readOnly = true)
@Slf4j
public class ProductService {
    
    private final ProductRepository productRepository;
    private final CacheManager cacheManager;
    private final MeterRegistry meterRegistry;
    
    private final Counter productViewCounter;
    private final Timer productOperationTimer;
    
    public ProductService(ProductRepository productRepository, CacheManager cacheManager, MeterRegistry meterRegistry) {
        this.productRepository = productRepository;
        this.cacheManager = cacheManager;
        this.meterRegistry = meterRegistry;
        
        this.productViewCounter = Counter.builder("products.viewed")
            .description("Number of products viewed")
            .register(meterRegistry);
        
        this.productOperationTimer = Timer.builder("products.operation.duration")
            .description("Duration of product operations")
            .register(meterRegistry);
    }
    
    /**
     * Récupération d'un produit avec cache.
     */
    @Cacheable(value = "products", key = "#id")
    public Optional<Product> getProductById(Long id) {
        return Timer.Sample.start(meterRegistry)
            .stop(productOperationTimer, () -> {
                log.debug("Fetching product by id: {}", id);
                productViewCounter.increment();
                return productRepository.findById(id);
            });
    }
    
    /**
     * Récupération d'un produit avec ses relations.
     */
    @Cacheable(value = "products", key = "#id + '_with_relations'")
    public Optional<Product> getProductWithRelations(Long id) {
        return Timer.Sample.start(meterRegistry)
            .stop(productOperationTimer, () -> {
                log.debug("Fetching product with relations by id: {}", id);
                return productRepository.findByIdWithCategoryAndImages(id);
            });
    }
    
    /**
     * Recherche de produits avec cache.
     */
    @Cacheable(value = "products", key = "#name + '_' + #categoryId + '_' + #minPrice + '_' + #maxPrice")
    public List<Product> searchProducts(String name, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice) {
        return Timer.Sample.start(meterRegistry)
            .stop(productOperationTimer, () -> {
                log.debug("Searching products with criteria - name: {}, categoryId: {}, minPrice: {}, maxPrice: {}", 
                         name, categoryId, minPrice, maxPrice);
                return productRepository.findProductsByCriteria(name, categoryId, minPrice, maxPrice, ProductStatus.ACTIVE);
            });
    }
    
    /**
     * Mise à jour d'un produit avec cache.
     */
    @Transactional
    @CacheEvict(value = "products", key = "#id")
    @CachePut(value = "products", key = "#id")
    public Product updateProduct(Long id, UpdateProductRequest request) {
        return Timer.Sample.start(meterRegistry)
            .stop(productOperationTimer, () -> {
                log.info("Updating product with id: {}", id);
                
                Product product = productRepository.findById(id)
                    .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));
                
                if (request.getName() != null) {
                    product.setName(request.getName());
                }
                
                if (request.getDescription() != null) {
                    product.setDescription(request.getDescription());
                }
                
                if (request.getPrice() != null) {
                    product.setPrice(request.getPrice());
                }
                
                if (request.getStockQuantity() != null) {
                    product.setStockQuantity(request.getStockQuantity());
                }
                
                Product updatedProduct = productRepository.save(product);
                log.info("Product updated successfully with id: {}", updatedProduct.getId());
                
                return updatedProduct;
            });
    }
    
    /**
     * Réduction du stock avec cache.
     */
    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public void reduceStock(Long id, Integer quantity) {
        Timer.Sample.start(meterRegistry)
            .stop(productOperationTimer, () -> {
                log.info("Reducing stock for product id: {} by quantity: {}", id, quantity);
                
                int updatedRows = productRepository.reduceStock(id, quantity);
                if (updatedRows == 0) {
                    throw new InsufficientStockException("Insufficient stock for product id: " + id);
                }
                
                log.info("Stock reduced successfully for product id: {}", id);
            });
    }
    
    /**
     * Nettoyage du cache.
     */
    @CacheEvict(value = "products", allEntries = true)
    public void clearProductCache() {
        log.info("Clearing product cache");
    }
    
    /**
     * Statistiques des produits.
     */
    @Cacheable(value = "product-statistics", key = "'all'")
    public ProductStatisticsDto getProductStatistics() {
        return Timer.Sample.start(meterRegistry)
            .stop(productOperationTimer, () -> {
                log.debug("Fetching product statistics");
                
                long totalProducts = productRepository.count();
                long activeProducts = productRepository.countByStatus(ProductStatus.ACTIVE);
                long inactiveProducts = productRepository.countByStatus(ProductStatus.INACTIVE);
                
                List<Object[]> categoryStats = productRepository.getProductCountByCategory();
                Map<String, Long> productsByCategory = categoryStats.stream()
                    .collect(Collectors.toMap(
                        stat -> (String) stat[0],
                        stat -> (Long) stat[1]
                    ));
                
                return ProductStatisticsDto.builder()
                    .totalProducts(totalProducts)
                    .activeProducts(activeProducts)
                    .inactiveProducts(inactiveProducts)
                    .productsByCategory(productsByCategory)
                    .generatedAt(LocalDateTime.now())
                    .build();
            });
    }
}
```

---

## Système de gestion produit/commande

### Service Order complet

```java
/**
 * Service Order complet avec gestion des commandes.
 */
@Service
@Transactional(readOnly = true)
@Slf4j
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final MeterRegistry meterRegistry;
    
    private final Counter orderCreatedCounter;
    private final Counter orderCompletedCounter;
    private final Timer orderOperationTimer;
    
    public OrderService(OrderRepository orderRepository, ProductRepository productRepository, 
                       CustomerRepository customerRepository, MeterRegistry meterRegistry) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.meterRegistry = meterRegistry;
        
        this.orderCreatedCounter = Counter.builder("orders.created")
            .description("Number of orders created")
            .register(meterRegistry);
        
        this.orderCompletedCounter = Counter.builder("orders.completed")
            .description("Number of orders completed")
            .register(meterRegistry);
        
        this.orderOperationTimer = Timer.builder("orders.operation.duration")
            .description("Duration of order operations")
            .register(meterRegistry);
    }
    
    /**
     * Création d'une commande.
     */
    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        return Timer.Sample.start(meterRegistry)
            .stop(orderOperationTimer, () -> {
                log.info("Creating order for customer: {}", request.getCustomerId());
                
                // Validation du client
                Customer customer = customerRepository.findById(request.getCustomerId())
                    .orElseThrow(() -> new CustomerNotFoundException("Customer not found"));
                
                // Création de la commande
                Order order = Order.builder()
                    .orderNumber(generateOrderNumber())
                    .customer(customer)
                    .orderDate(LocalDateTime.now())
                    .status(OrderStatus.PENDING)
                    .build();
                
                // Ajout des articles
                for (CreateOrderItemRequest itemRequest : request.getItems()) {
                    Product product = productRepository.findById(itemRequest.getProductId())
                        .orElseThrow(() -> new ProductNotFoundException("Product not found"));
                    
                    if (!product.isInStock()) {
                        throw new InsufficientStockException("Product out of stock: " + product.getName());
                    }
                    
                    if (product.getStockQuantity() < itemRequest.getQuantity()) {
                        throw new InsufficientStockException("Insufficient stock for product: " + product.getName());
                    }
                    
                    OrderItem orderItem = OrderItem.builder()
                        .order(order)
                        .product(product)
                        .quantity(itemRequest.getQuantity())
                        .unitPrice(product.getPrice())
                        .build();
                    
                    order.addItem(orderItem);
                    
                    // Réduction du stock
                    product.reduceStock(itemRequest.getQuantity());
                    productRepository.save(product);
                }
                
                // Calcul du total
                order.recalculateTotal();
                
                // Sauvegarde
                Order savedOrder = orderRepository.save(order);
                
                // Mise à jour des métriques
                orderCreatedCounter.increment();
                
                log.info("Order created successfully with id: {}", savedOrder.getId());
                return savedOrder;
            });
    }
    
    /**
     * Confirmation d'une commande.
     */
    @Transactional
    public Order confirmOrder(Long orderId) {
        return Timer.Sample.start(meterRegistry)
            .stop(orderOperationTimer, () -> {
                log.info("Confirming order with id: {}", orderId);
                
                Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new OrderNotFoundException("Order not found"));
                
                order.confirm();
                
                Order confirmedOrder = orderRepository.save(order);
                log.info("Order confirmed successfully with id: {}", confirmedOrder.getId());
                
                return confirmedOrder;
            });
    }
    
    /**
     * Expédition d'une commande.
     */
    @Transactional
    public Order shipOrder(Long orderId) {
        return Timer.Sample.start(meterRegistry)
            .stop(orderOperationTimer, () -> {
                log.info("Shipping order with id: {}", orderId);
                
                Order order = orderRepository.findByIdWithShippingAndPayment(orderId)
                    .orElseThrow(() -> new OrderNotFoundException("Order not found"));
                
                order.ship();
                
                Order shippedOrder = orderRepository.save(order);
                log.info("Order shipped successfully with id: {}", shippedOrder.getId());
                
                return shippedOrder;
            });
    }
    
    /**
     * Livraison d'une commande.
     */
    @Transactional
    public Order deliverOrder(Long orderId) {
        return Timer.Sample.start(meterRegistry)
            .stop(orderOperationTimer, () -> {
                log.info("Delivering order with id: {}", orderId);
                
                Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new OrderNotFoundException("Order not found"));
                
                order.deliver();
                
                Order deliveredOrder = orderRepository.save(order);
                
                // Mise à jour des métriques
                orderCompletedCounter.increment();
                
                log.info("Order delivered successfully with id: {}", deliveredOrder.getId());
                return deliveredOrder;
            });
    }
    
    /**
     * Annulation d'une commande.
     */
    @Transactional
    public Order cancelOrder(Long orderId, String reason) {
        return Timer.Sample.start(meterRegistry)
            .stop(orderOperationTimer, () -> {
                log.info("Cancelling order with id: {}, reason: {}", orderId, reason);
                
                Order order = orderRepository.findByIdWithItemsAndProducts(orderId)
                    .orElseThrow(() -> new OrderNotFoundException("Order not found"));
                
                order.cancel();
                
                Order cancelledOrder = orderRepository.save(order);
                log.info("Order cancelled successfully with id: {}", cancelledOrder.getId());
                
                return cancelledOrder;
            });
    }
    
    /**
     * Récupération des commandes d'un client.
     */
    public Page<Order> getCustomerOrders(Long customerId, Pageable pageable) {
        return Timer.Sample.start(meterRegistry)
            .stop(orderOperationTimer, () -> {
                log.debug("Fetching orders for customer: {}", customerId);
                return orderRepository.findByCustomerIdOrderByOrderDateDesc(customerId, pageable);
            });
    }
    
    /**
     * Statistiques des commandes.
     */
    public OrderStatisticsDto getOrderStatistics() {
        return Timer.Sample.start(meterRegistry)
            .stop(orderOperationTimer, () -> {
                log.debug("Fetching order statistics");
                
                long totalOrders = orderRepository.count();
                long pendingOrders = orderRepository.countByStatus(OrderStatus.PENDING);
                long completedOrders = orderRepository.countByStatus(OrderStatus.DELIVERED);
                
                List<Object[]> statusStats = orderRepository.getOrderCountByStatus();
                Map<String, Long> ordersByStatus = statusStats.stream()
                    .collect(Collectors.toMap(
                        stat -> (String) stat[0],
                        stat -> (Long) stat[1]
                    ));
                
                return OrderStatisticsDto.builder()
                    .totalOrders(totalOrders)
                    .pendingOrders(pendingOrders)
                    .completedOrders(completedOrders)
                    .ordersByStatus(ordersByStatus)
                    .generatedAt(LocalDateTime.now())
                    .build();
            });
    }
    
    /**
     * Génération du numéro de commande.
     */
    private String generateOrderNumber() {
        return "ORD-" + System.currentTimeMillis() + "-" + ThreadLocalRandom.current().nextInt(1000, 9999);
    }
}
```

---

## Exercices pratiques

### Exercice 1 : Système de gestion de produits complet

**Objectif :** Créer un système complet de gestion de produits avec JPA/Hibernate.

**Instructions :**
1. Créez des entités Product, Category, ProductImage, ProductReview
2. Implémentez des relations JPA appropriées
3. Créez des repositories avec requêtes optimisées
4. Implémentez des services avec gestion d'erreurs
5. Ajoutez la pagination et la recherche
6. Configurez le cache et les métriques
7. Testez avec des données volumineuses

### Exercice 2 : Système de commandes avec gestion de stock

**Objectif :** Implémenter un système de commandes avec gestion de stock en temps réel.

**Instructions :**
1. Créez des entités Order, OrderItem, Customer
2. Implémentez la gestion de stock avec verrous optimistes
3. Créez des services pour la gestion des commandes
4. Ajoutez la validation des commandes
5. Implémentez les transitions d'état des commandes
6. Configurez les migrations avec Flyway
7. Testez la concurrence et les performances

### Exercice 3 : Optimisation des performances de base de données

**Objectif :** Optimiser les performances d'une base de données avec JPA/Hibernate.

**Instructions :**
1. Analysez les requêtes générées par Hibernate
2. Optimisez les requêtes avec des jointures appropriées
3. Configurez le cache de second niveau
4. Implémentez des requêtes natives optimisées
5. Ajoutez des index appropriés
6. Mesurez les performances avant/après
7. Documentez les optimisations

---

## Quiz de validation

### Question 1
Quel est l'avantage principal de JPA/Hibernate ?

**A)** Il est plus rapide que JDBC
**B)** Il fournit une abstraction orientée objet pour les bases de données
**C)** Il consomme moins de mémoire
**D)** Il évite les erreurs SQL

### Question 2
Quelle est la meilleure pratique pour les relations JPA ?

**A)** Utiliser toujours FetchType.EAGER
**B)** Utiliser FetchType.LAZY et charger les relations quand nécessaire
**C)** Éviter les relations
**D)** Utiliser des requêtes natives

### Question 3
Quel est l'avantage des migrations avec Flyway ?

**A)** Elles sont plus rapides que les scripts SQL
**B)** Elles permettent de gérer l'évolution du schéma de base de données
**C)** Elles évitent les erreurs de syntaxe
**D)** Elles consomment moins de ressources

### Question 4
Quelle est la meilleure pratique pour optimiser les performances JPA ?

**A)** Utiliser toujours des requêtes natives
**B)** Configurer le cache et optimiser les requêtes
**C)** Éviter les jointures
**D)** Utiliser des transactions courtes

---

## Résumé du chapitre

### Points clés à retenir

1. **JPA/Hibernate** : Abstraction orientée objet pour les bases de données
2. **Relations** : Utilisez FetchType.LAZY et chargez les relations quand nécessaire
3. **Requêtes optimisées** : Jointures appropriées et requêtes natives pour les cas complexes
4. **Migrations** : Flyway pour gérer l'évolution du schéma
5. **Cache et optimisations** : Cache de second niveau et optimisations de performance

### Bonnes pratiques établies

- Utilisez FetchType.LAZY pour les relations par défaut
- Implémentez des requêtes optimisées avec des jointures appropriées
- Configurez le cache de second niveau pour les entités fréquemment accédées
- Utilisez des migrations pour gérer l'évolution du schéma
- Mesurez et optimisez les performances régulièrement

### Prochaines étapes

Dans le chapitre suivant, nous explorerons :
- La sécurité et l'authentification
- Spring Security moderne avec JWT et OAuth2
- La gestion des rôles et permissions
- Un projet pratique : API sécurisée avec JWT

### Ressources complémentaires

- [Hibernate Documentation](https://hibernate.org/orm/documentation/)
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [Flyway Documentation](https://flywaydb.org/documentation/)
- [JPA Best Practices](https://www.oracle.com/java/technologies/persistence-jsp.html)

---

**🎯 Défi personnel :** Créez un système de gestion de produits et commandes complet avec JPA/Hibernate. Implémentez la gestion de stock, les commandes, et les optimisations de performance. Testez avec des milliers de produits et commandes.

**📝 Journal d'apprentissage :** Notez les optimisations de performance que vous avez observées avec JPA/Hibernate. Quels sont vos cas d'usage préférés pour les requêtes natives vs les requêtes JPA ?
