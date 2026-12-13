package io.github.codebynessa.stock_control.product;

import io.github.codebynessa.stock_control.category.Category;
import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50, unique = true)
    private String sku;

    @Column(nullable = false, length = 150)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(nullable = false)
    private int minimumStock;

    @Column(nullable = false)
    private int balance;

    @Column(nullable = false)
    private boolean active = true;

    protected Product() {
    }

    public Product(String sku, String name, Category category, int minimumStock) {
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.minimumStock = minimumStock;
    }

    public Long getId() { return id; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public int getMinimumStock() { return minimumStock; }
    public int getBalance() { return balance; }
    public boolean isActive() { return active; }

    public void update(String name, Category category, int minimumStock) {
        this.name = name;
        this.category = category;
        this.minimumStock = minimumStock;
    }

    public void deactivate() {
        this.active = false;
    }
}