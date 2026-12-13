package io.github.codebynessa.stock_control.movement;

import io.github.codebynessa.stock_control.product.Product;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "stock_movements")
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private MovementType type;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, length = 255)
    private String reason;

    @Column(nullable = false)
    private Instant occurredAt = Instant.now();

    protected StockMovement() {
    }

    public StockMovement(Product product, MovementType type, int quantity, String reason) {
        this.product = product;
        this.type = type;
        this.quantity = quantity;
        this.reason = reason;
    }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public MovementType getType() { return type; }
    public int getQuantity() { return quantity; }
    public String getReason() { return reason; }
    public Instant getOccurredAt() { return occurredAt; }
}