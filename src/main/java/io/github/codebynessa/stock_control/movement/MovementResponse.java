package io.github.codebynessa.stock_control.movement;

import java.time.Instant;

public record MovementResponse(Long id, Long productId, MovementType type, int quantity,
                               String reason, Instant occurredAt) {

    public static MovementResponse from(StockMovement m) {
        return new MovementResponse(m.getId(), m.getProduct().getId(), m.getType(),
                m.getQuantity(), m.getReason(), m.getOccurredAt());
    }
}