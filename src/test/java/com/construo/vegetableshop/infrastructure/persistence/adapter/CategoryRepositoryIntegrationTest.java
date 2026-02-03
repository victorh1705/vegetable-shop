package com.construo.vegetableshop.infrastructure.persistence.adapter;

import com.construo.vegetableshop.IntegrationTestBase;
import com.construo.vegetableshop.TestDataFactory;
import com.construo.vegetableshop.domain.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class CategoryRepositoryIntegrationTest extends IntegrationTestBase {

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void shouldSaveAndFindCategory() {
        final var category = TestDataFactory.createCategory();

        final var savedCategory = categoryRepository.save(category);

        assertThat(savedCategory.getId()).isNotNull();
        assertThat(savedCategory.getName()).isEqualTo(category.getName());
        assertThat(savedCategory.getDescription()).isEqualTo(category.getDescription());
    }

    @Test
    void shouldFindCategoryById() {
        final var category = TestDataFactory.createCategory();
        final var savedCategory = categoryRepository.save(category);

        final var foundCategory = categoryRepository.findById(savedCategory.getId());

        assertThat(foundCategory).isPresent();
        assertThat(foundCategory.get().getName()).isEqualTo(category.getName());
    }

    @Test
    void shouldFindCategoryByName() {
        final var category = TestDataFactory.createCategory();
        categoryRepository.save(category);

        final var foundCategory = categoryRepository.findByName(category.getName());

        assertThat(foundCategory).isPresent();
        assertThat(foundCategory.get().getDescription()).isEqualTo(category.getDescription());
    }

    @Test
    void shouldReturnEmptyWhenCategoryNotFound() {
        final var foundCategory = categoryRepository.findById(999L);

        assertThat(foundCategory).isEmpty();
    }

    @Test
    void shouldFindAllCategories() {
        final var category1 = TestDataFactory.createCategory("Leafy Greens");
        final var category2 = TestDataFactory.createCategory("Root Vegetables");
        categoryRepository.save(category1);
        categoryRepository.save(category2);

        final var categories = categoryRepository.findAll();

        assertThat(categories).hasSize(2);
    }

    @Test
    void shouldDeleteCategory() {
        final var category = TestDataFactory.createCategory();
        final var savedCategory = categoryRepository.save(category);

        categoryRepository.deleteById(savedCategory.getId());

        final var foundCategory = categoryRepository.findById(savedCategory.getId());
        assertThat(foundCategory).isEmpty();
    }

    @Test
    void shouldCheckIfNameExists() {
        final var category = TestDataFactory.createCategory();
        categoryRepository.save(category);

        assertThat(categoryRepository.existsByName(category.getName())).isTrue();
        assertThat(categoryRepository.existsByName("Nonexistent Category")).isFalse();
    }

    @Test
    void shouldUpdateCategory() {
        final var category = TestDataFactory.createCategory();
        final var savedCategory = categoryRepository.save(category);

        final var updatedCategory = savedCategory.withName("Updated Category");
        final var result = categoryRepository.save(updatedCategory);

        assertThat(result.getName()).isEqualTo("Updated Category");
        assertThat(result.getId()).isEqualTo(savedCategory.getId());
    }
}
