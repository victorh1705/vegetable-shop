package com.construo.vegetableshop.application.service;

import com.construo.vegetableshop.application.exception.ValidationException;
import com.construo.vegetableshop.application.validation.CategoryValidator;
import com.construo.vegetableshop.domain.model.Category;
import com.construo.vegetableshop.domain.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryValidator categoryValidator;

    private CategoryService categoryService;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryService(categoryRepository, categoryValidator);
    }

    @Test
    void shouldCreateCategory() {
        final var name = "Leafy Greens";
        final var description = "Fresh leafy vegetables";

        when(categoryRepository.existsByName(name)).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> {
            final var category = invocation.getArgument(0, Category.class);
            return Category.reconstitute(1L, category.getName(), category.getDescription(),
                    category.getCreatedAt(), category.getUpdatedAt());
        });

        final var result = categoryService.createCategory(name, description);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo(name);
        assertThat(result.getDescription()).isEqualTo(description);
        verify(categoryValidator).validateCreate(name);
    }

    @Test
    void shouldThrowWhenCreatingCategoryWithExistingName() {
        final var name = "Existing Category";

        when(categoryRepository.existsByName(name)).thenReturn(true);

        assertThatThrownBy(() -> categoryService.createCategory(name, "Description"))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Category name already exists");

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenValidationFails() {
        doThrow(new ValidationException("Name cannot be null or blank"))
                .when(categoryValidator).validateCreate(null);

        assertThatThrownBy(() -> categoryService.createCategory(null, "Description"))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Name cannot be null or blank");
    }

    @Test
    void shouldFindCategoryById() {
        final var category = createTestCategory(1L);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        final var result = categoryService.findById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(1L);
    }

    @Test
    void shouldReturnEmptyWhenCategoryNotFound() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        final var result = categoryService.findById(99L);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindCategoryByName() {
        final var name = "Leafy Greens";
        final var category = createTestCategory(1L);
        when(categoryRepository.findByName(name)).thenReturn(Optional.of(category));

        final var result = categoryService.findByName(name);

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo(name);
    }

    @Test
    void shouldFindAllCategories() {
        final var categories = List.of(createTestCategory(1L), createTestCategory(2L));
        when(categoryRepository.findAll()).thenReturn(categories);

        final var result = categoryService.findAll();

        assertThat(result).hasSize(2);
    }

    @Test
    void shouldUpdateCategoryName() {
        final var category = createTestCategory(1L);
        final var newName = "Updated Name";

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByName(newName)).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final var result = categoryService.updateName(1L, newName);

        assertThat(result.getName()).isEqualTo(newName);
        verify(categoryValidator).validateUpdateName(newName);
    }

    @Test
    void shouldAllowUpdatingCategoryToSameName() {
        final var category = createTestCategory(1L);
        final var sameName = "Leafy Greens";

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByName(sameName)).thenReturn(true);
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final var result = categoryService.updateName(1L, sameName);

        assertThat(result.getName()).isEqualTo(sameName);
    }

    @Test
    void shouldThrowWhenUpdatingNameToExistingName() {
        final var category = createTestCategory(1L);
        final var existingName = "Existing Name";

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByName(existingName)).thenReturn(true);

        assertThatThrownBy(() -> categoryService.updateName(1L, existingName))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Category name already exists");
    }

    @Test
    void shouldThrowWhenUpdatingNameOfNonExistentCategory() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.updateName(99L, "New Name"))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Category not found");
    }

    @Test
    void shouldUpdateCategoryDescription() {
        final var category = createTestCategory(1L);
        final var newDescription = "Updated Description";

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final var result = categoryService.updateDescription(1L, newDescription);

        assertThat(result.getDescription()).isEqualTo(newDescription);
    }

    @Test
    void shouldDeleteCategory() {
        final var category = createTestCategory(1L);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        categoryService.deleteById(1L);

        verify(categoryRepository).deleteById(1L);
    }

    @Test
    void shouldThrowWhenDeletingNonExistentCategory() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.deleteById(99L))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Category not found");

        verify(categoryRepository, never()).deleteById(any());
    }

    private Category createTestCategory(final Long id) {
        final var now = LocalDateTime.now();
        return Category.reconstitute(id, "Leafy Greens", "Fresh leafy vegetables", now, now);
    }
}
