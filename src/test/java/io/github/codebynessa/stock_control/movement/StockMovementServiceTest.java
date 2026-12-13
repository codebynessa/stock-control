package io.github.codebynessa.stock_control.movement;

import io.github.codebynessa.stock_control.product.Product;
import io.github.codebynessa.stock_control.product.ProductNotFoundException;
import io.github.codebynessa.stock_control.product.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockMovementServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockMovementRepository movementRepository;

    @InjectMocks
    private StockMovementService service;

    private Product activeProduct() {
        Product product = mock(Product.class);
        when(product.isActive()).thenReturn(true);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        return product;
    }

    @Test
    void registersAnExitWhenThereIsEnoughStock() {
        activeProduct();
        when(productRepository.decreaseBalance(1L, 3)).thenReturn(1);
        when(movementRepository.save(any(StockMovement.class))).thenAnswer(inv -> inv.getArgument(0));

        StockMovement movement = service.register(1L, MovementType.EXIT, 3, "sale");

        assertThat(movement.getType()).isEqualTo(MovementType.EXIT);
        assertThat(movement.getQuantity()).isEqualTo(3);
        verify(movementRepository).save(any(StockMovement.class));
    }

    @Test
    void rejectsAnExitWhenBalanceIsInsufficientAndRegistersNothing() {
        activeProduct();
        when(productRepository.decreaseBalance(1L, 11)).thenReturn(0);

        assertThatThrownBy(() -> service.register(1L, MovementType.EXIT, 11, "sale"))
                .isInstanceOf(InsufficientStockException.class);

        verify(movementRepository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -3})
    void rejectsQuantityThatIsNotPositive(int quantity) {
        assertThatThrownBy(() -> service.register(1L, MovementType.EXIT, quantity, "sale"))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(productRepository, movementRepository);
    }

    @Test
    void rejectsABlankReason() {
        assertThatThrownBy(() -> service.register(1L, MovementType.ENTRY, 5, "   "))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(productRepository, movementRepository);
    }

    @Test
    void rejectsAProductThatDoesNotExist() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.register(99L, MovementType.EXIT, 1, "sale"))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void rejectsAnInactiveProduct() {
        Product product = mock(Product.class);
        when(product.isActive()).thenReturn(false);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> service.register(1L, MovementType.ENTRY, 5, "restock"))
                .isInstanceOf(InactiveProductException.class);

        verify(productRepository, never()).increaseBalance(anyLong(), anyInt());
        verify(movementRepository, never()).save(any());
    }
}