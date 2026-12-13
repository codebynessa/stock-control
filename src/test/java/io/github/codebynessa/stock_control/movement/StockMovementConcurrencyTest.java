package io.github.codebynessa.stock_control.movement;

import io.github.codebynessa.stock_control.TestcontainersConfiguration;
import io.github.codebynessa.stock_control.category.Category;
import io.github.codebynessa.stock_control.category.CategoryRepository;
import io.github.codebynessa.stock_control.product.Product;
import io.github.codebynessa.stock_control.product.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class StockMovementConcurrencyTest {

    @Autowired
    private StockMovementService service;
    @Autowired
    private StockMovementRepository movementRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeEach
    void cleanDatabase() {
        movementRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @Test
    void twoSimultaneousExitsOfTheWholeBalanceNeverMakeItNegative() throws Exception {
        Category category = categoryRepository.save(new Category("Test"));
        Product product = productRepository.save(new Product("SKU-1", "Product", category, 0));
        service.register(product.getId(), MovementType.ENTRY, 5, "initial stock");

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            results.add(pool.submit(() -> {
                start.await();
                try {
                    service.register(product.getId(), MovementType.EXIT, 5, "concurrent exit");
                    return true;
                } catch (InsufficientStockException e) {
                    return false;
                }
            }));
        }
        start.countDown();

        long successes = 0;
        for (Future<Boolean> result : results) {
            if (result.get()) {
                successes++;
            }
        }
        pool.shutdown();

        assertThat(successes).isEqualTo(1);
        assertThat(productRepository.findById(product.getId()).orElseThrow().getBalance()).isZero();
        assertThat(movementRepository.count()).isEqualTo(2);
    }
}