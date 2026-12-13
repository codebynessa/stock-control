package io.github.codebynessa.stock_control.movement;

public class InactiveProductException extends RuntimeException {
    public InactiveProductException(Long productId) {
        super("Product is inactive: " + productId);
    }
}