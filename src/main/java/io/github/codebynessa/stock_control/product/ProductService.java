package io.github.codebynessa.stock_control.product;

import io.github.codebynessa.stock_control.category.CategoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final CategoryService categoryService;

    public ProductService(ProductRepository repository, CategoryService categoryService) {
        this.repository = repository;
        this.categoryService = categoryService;
    }

    @Transactional
    public Product create(ProductRequest request) {
        return repository.save(new Product(request.sku().trim(), request.name().trim(),
                categoryService.get(request.categoryId()), request.minimumStock()));
    }

    @Transactional(readOnly = true)
    public Product get(Long id) {
        return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Page<Product> search(String q, Long categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("name"));
        String text = q == null ? "" : q.trim();
        return categoryId == null
                ? repository.search(text, pageable)
                : repository.searchByCategory(text, categoryId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Product> lowStock(int page, int size) {
        return repository.findLowStock(PageRequest.of(page, Math.min(size, 100), Sort.by("name")));
    }

    @Transactional
    public Product update(Long id, ProductUpdateRequest request) {
        Product product = get(id);
        product.update(request.name().trim(), categoryService.get(request.categoryId()), request.minimumStock());
        return product;
    }

    @Transactional
    public void deactivate(Long id) {
        get(id).deactivate();
    }
}