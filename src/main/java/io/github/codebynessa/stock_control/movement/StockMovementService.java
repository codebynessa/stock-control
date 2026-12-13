package io.github.codebynessa.stock_control.movement;

import io.github.codebynessa.stock_control.product.Product;
import io.github.codebynessa.stock_control.product.ProductNotFoundException;
import io.github.codebynessa.stock_control.product.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Pageable;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
@Service
public class StockMovementService {

    private final ProductRepository productRepository;
    private final StockMovementRepository movementRepository;

    public StockMovementService(ProductRepository productRepository,
                                StockMovementRepository movementRepository) {
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
    }

    @Transactional
    public StockMovement register(Long productId, MovementType type, int quantity, String reason) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Reason is required");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        if (!product.isActive()) {
            throw new InactiveProductException(productId);
        }

        if (type == MovementType.EXIT) {
            if (productRepository.decreaseBalance(productId, quantity) == 0) {
                throw new InsufficientStockException(productId, quantity);
            }
        } else if (productRepository.increaseBalance(productId, quantity) == 0) {
            throw new InactiveProductException(productId);
        }

        return movementRepository.save(new StockMovement(product, type, quantity, reason));

    }
    @Transactional(readOnly = true)
    public Page<StockMovement> history(Long productId, MovementType type, Instant from, Instant to,
                                       int page, int size) {
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException(productId);
        }
        Instant start = from != null ? from : Instant.EPOCH;
        Instant end = to != null ? to : Instant.parse("3000-01-01T00:00:00Z");
        Pageable pageable = PageRequest.of(page, Math.min(size, 100));
        return type == null
                ? movementRepository.findByProductIdAndOccurredAtBetweenOrderByOccurredAtDesc(
                productId, start, end, pageable)
                : movementRepository.findByProductIdAndTypeAndOccurredAtBetweenOrderByOccurredAtDesc(
                productId, type, start, end, pageable);
    }
}