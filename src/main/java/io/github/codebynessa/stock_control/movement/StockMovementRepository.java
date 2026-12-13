package io.github.codebynessa.stock_control.movement;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Pageable;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    Page<StockMovement> findByProductIdAndOccurredAtBetweenOrderByOccurredAtDesc(
            Long productId, Instant from, Instant to, Pageable pageable);

    Page<StockMovement> findByProductIdAndTypeAndOccurredAtBetweenOrderByOccurredAtDesc(
            Long productId, MovementType type, Instant from, Instant to, Pageable pageable);
}