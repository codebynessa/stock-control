package io.github.codebynessa.stock_control.category;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Category create(String name) {
        return repository.save(new Category(name.trim()));
    }

    @Transactional(readOnly = true)
    public List<Category> list() {
        return repository.findAll(Sort.by("name"));
    }

    @Transactional(readOnly = true)
    public Category get(Long id) {
        return repository.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
    }

    @Transactional
    public Category rename(Long id, String name) {
        Category category = get(id);
        category.rename(name.trim());
        return category;
    }

    @Transactional
    public void deactivate(Long id) {
        get(id).deactivate();
    }
}