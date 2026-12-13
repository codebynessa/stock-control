package io.github.codebynessa.stock_control.movement;

import io.github.codebynessa.stock_control.common.PageResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api")
public class MovementController {

    private final StockMovementService service;

    public MovementController(StockMovementService service) {
        this.service = service;
    }

    @PostMapping("/movements")
    @ResponseStatus(HttpStatus.CREATED)
    public MovementResponse register(@Valid @RequestBody MovementRequest request) {
        return MovementResponse.from(service.register(
                request.productId(), request.type(), request.quantity(), request.reason()));
    }

    @GetMapping("/products/{productId}/movements")
    public PageResponse<MovementResponse> history(@PathVariable Long productId,
                                                  @RequestParam(required = false) MovementType type,
                                                  @RequestParam(required = false) Instant from,
                                                  @RequestParam(required = false) Instant to,
                                                  @RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(service.history(productId, type, from, to, page, size)
                .map(MovementResponse::from));
    }
}