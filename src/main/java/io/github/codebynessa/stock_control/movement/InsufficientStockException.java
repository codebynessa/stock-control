package io.github.codebynessa.stock_control.movement;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(Long productId, int quantity) {
        super("Insufficient stock for product " + productId + ": requested " + quantity);
    }
}