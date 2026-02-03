package com.construo.vegetableshop.application.service;

import com.construo.vegetableshop.application.exception.ValidationException;
import com.construo.vegetableshop.application.validation.CategoryValidator;
import com.construo.vegetableshop.domain.model.Category;
import com.construo.vegetableshop.domain.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryValidator categoryValidator;

    public CategoryService(final CategoryRepository categoryRepository, final CategoryValidator categoryValidator) {
        this.categoryRepository = categoryRepository;
        this.categoryValidator = categoryValidator;
    }

    public Category createCategory(final String name, final String description) {
        categoryValidator.validateCreate(name);

        if (categoryRepository.existsByName(name)) {
            throw new ValidationException("Category name already exists");
        }

        final var category = Category.create(name, description);
        return categoryRepository.save(category);
    }

    @Transactional(readOnly = true)
    public Optional<Category> findById(final Long id) {
        return categoryRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Category> findByName(final String name) {
        return categoryRepository.findByName(name);
    }

    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Category updateName(final Long id, final String newName) {
        categoryValidator.validateUpdateName(newName);

        final var category = categoryRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Category not found"));

        if (categoryRepository.existsByName(newName) && !category.getName().equals(newName)) {
            throw new ValidationException("Category name already exists");
        }

        final var updatedCategory = category.withName(newName);
        return categoryRepository.save(updatedCategory);
    }

    public Category updateDescription(final Long id, final String newDescription) {
        final var category = categoryRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Category not found"));

        final var updatedCategory = category.withDescription(newDescription);
        return categoryRepository.save(updatedCategory);
    }

    public void deleteById(final Long id) {
        if (categoryRepository.findById(id).isEmpty()) {
            throw new ValidationException("Category not found");
        }
        categoryRepository.deleteById(id);
    }
}
