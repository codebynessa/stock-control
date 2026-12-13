package io.github.codebynessa.stock_control.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductUpdateRequest(
        @NotBlank @Size(max = 150) String name,
        @NotNull Long categoryId,
        @PositiveOrZero int minimumStock) {
}