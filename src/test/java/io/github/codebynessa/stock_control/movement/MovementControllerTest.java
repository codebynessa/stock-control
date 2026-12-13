package io.github.codebynessa.stock_control.movement;

import io.github.codebynessa.stock_control.product.Product;
import io.github.codebynessa.stock_control.product.ProductNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MovementController.class)
class MovementControllerTest {

    private static final String VALID_EXIT = """
            {"productId": 1, "type": "EXIT", "quantity": 3, "reason": "sale"}""";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private StockMovementService service;

    @Test
    void createsAMovementAndReturns201() throws Exception {
        Product product = mock(Product.class);
        when(product.getId()).thenReturn(1L);
        when(service.register(anyLong(), any(), anyInt(), any()))
                .thenReturn(new StockMovement(product, MovementType.EXIT, 3, "sale"));

        mvc.perform(post("/api/movements").contentType(MediaType.APPLICATION_JSON).content(VALID_EXIT))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.type").value("EXIT"))
                .andExpect(jsonPath("$.quantity").value(3));
    }

    @Test
    void rejectsQuantityZeroWith400AndDoesNotCallTheService() throws Exception {
        String body = """
                {"productId": 1, "type": "EXIT", "quantity": 0, "reason": "sale"}""";

        mvc.perform(post("/api/movements").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.quantity").exists());

        verifyNoInteractions(service);
    }

    @Test
    void returns409WhenThereIsNotEnoughStock() throws Exception {
        when(service.register(anyLong(), any(), anyInt(), any()))
                .thenThrow(new InsufficientStockException(1L, 3));

        mvc.perform(post("/api/movements").contentType(MediaType.APPLICATION_JSON).content(VALID_EXIT))
                .andExpect(status().isConflict());
    }

    @Test
    void returns404WhenTheProductDoesNotExist() throws Exception {
        when(service.register(anyLong(), any(), anyInt(), any()))
                .thenThrow(new ProductNotFoundException(1L));

        mvc.perform(post("/api/movements").contentType(MediaType.APPLICATION_JSON).content(VALID_EXIT))
                .andExpect(status().isNotFound());
    }
}