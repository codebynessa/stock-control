package io.github.codebynessa.stock_control.movement;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MovementRequest(
        @NotNull Long productId,
        @NotNull MovementType type,
        @Positive int quantity,
        @NotBlank @Size(max = 255) String reason) {
}