package io.github.codebynessa.stock_control.movement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.awt.print.Pageable;
import java.time.Instant;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    Page<StockMovement> findByProductIdAndOccurredAtBetweenOrderByOccurredAtDesc(
            Long productId, Instant from, Instant to, Pageable pageable);

    Page<StockMovement> findByProductIdAndTypeAndOccurredAtBetweenOrderByOccurredAtDesc(
            Long productId, MovementType type, Instant from, Instant to, Pageable pageable);
}