package com.construo.vegetableshop.application.service;

import com.construo.vegetableshop.application.exception.ValidationException;
import com.construo.vegetableshop.application.validation.VegetableValidator;
import com.construo.vegetableshop.domain.exception.InsufficientStockException;
import com.construo.vegetableshop.domain.model.Category;
import com.construo.vegetableshop.domain.model.Vegetable;
import com.construo.vegetableshop.domain.repository.CategoryRepository;
import com.construo.vegetableshop.domain.repository.VegetableRepository;
import com.construo.vegetableshop.domain.valueobject.Money;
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
class VegetableServiceTest {

    @Mock
    private VegetableRepository vegetableRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private VegetableValidator vegetableValidator;

    private VegetableService vegetableService;

    @BeforeEach
    void setUp() {
        vegetableService = new VegetableService(vegetableRepository, categoryRepository, vegetableValidator);
    }

    @Test
    void shouldCreateVegetable() {
        final var name = "Spinach";
        final var description = "Fresh organic spinach";
        final var price = Money.of(2.99);
        final var stockQuantity = 100;
        final var categoryId = 1L;

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(createTestCategory()));
        when(vegetableRepository.save(any(Vegetable.class))).thenAnswer(invocation -> {
            final var vegetable = invocation.getArgument(0, Vegetable.class);
            return Vegetable.reconstitute(1L, vegetable.getName(), vegetable.getDescription(),
                    vegetable.getPrice(), vegetable.getStockQuantity(), vegetable.getCategoryId(),
                    vegetable.getCreatedAt(), vegetable.getUpdatedAt());
        });

        final var result = vegetableService.createVegetable(name, description, price, stockQuantity, categoryId);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo(name);
        assertThat(result.getPrice()).isEqualTo(price);
        assertThat(result.getStockQuantity()).isEqualTo(stockQuantity);
        verify(vegetableValidator).validateCreate(name, price, stockQuantity, categoryId);
    }

    @Test
    void shouldThrowWhenCreatingVegetableWithNonExistentCategory() {
        final var categoryId = 99L;

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> vegetableService.createVegetable("Spinach", "Desc", Money.of(2.99), 100, categoryId))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Category not found");

        verify(vegetableRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenValidationFails() {
        doThrow(new ValidationException("Name cannot be null or blank"))
                .when(vegetableValidator).validateCreate(null, Money.of(2.99), 100, 1L);

        assertThatThrownBy(() -> vegetableService.createVegetable(null, "Desc", Money.of(2.99), 100, 1L))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Name cannot be null or blank");
    }

    @Test
    void shouldFindVegetableById() {
        final var vegetable = createTestVegetable(1L);
        when(vegetableRepository.findById(1L)).thenReturn(Optional.of(vegetable));

        final var result = vegetableService.findById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(1L);
    }

    @Test
    void shouldReturnEmptyWhenVegetableNotFound() {
        when(vegetableRepository.findById(99L)).thenReturn(Optional.empty());

        final var result = vegetableService.findById(99L);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindAllVegetables() {
        final var vegetables = List.of(createTestVegetable(1L), createTestVegetable(2L));
        when(vegetableRepository.findAll()).thenReturn(vegetables);

        final var result = vegetableService.findAll();

        assertThat(result).hasSize(2);
    }

    @Test
    void shouldFindVegetablesByCategoryId() {
        final var categoryId = 1L;
        final var vegetables = List.of(createTestVegetable(1L), createTestVegetable(2L));
        when(vegetableRepository.findByCategoryId(categoryId)).thenReturn(vegetables);

        final var result = vegetableService.findByCategoryId(categoryId);

        assertThat(result).hasSize(2);
    }

    @Test
    void shouldFindVegetablesInStock() {
        final var vegetables = List.of(createTestVegetable(1L));
        when(vegetableRepository.findInStock()).thenReturn(vegetables);

        final var result = vegetableService.findInStock();

        assertThat(result).hasSize(1);
    }

    @Test
    void shouldUpdateVegetablePrice() {
        final var vegetable = createTestVegetable(1L);
        final var newPrice = Money.of(3.99);

        when(vegetableRepository.findById(1L)).thenReturn(Optional.of(vegetable));
        when(vegetableRepository.save(any(Vegetable.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final var result = vegetableService.updatePrice(1L, newPrice);

        assertThat(result.getPrice()).isEqualTo(newPrice);
        verify(vegetableValidator).validateUpdatePrice(newPrice);
    }

    @Test
    void shouldThrowWhenUpdatingPriceOfNonExistentVegetable() {
        when(vegetableRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> vegetableService.updatePrice(99L, Money.of(3.99)))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Vegetable not found");
    }

    @Test
    void shouldUpdateStockQuantity() {
        final var vegetable = createTestVegetable(1L);
        final var newQuantity = 50;

        when(vegetableRepository.findById(1L)).thenReturn(Optional.of(vegetable));
        when(vegetableRepository.save(any(Vegetable.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final var result = vegetableService.updateStockQuantity(1L, newQuantity);

        assertThat(result.getStockQuantity()).isEqualTo(newQuantity);
        verify(vegetableValidator).validateUpdateStockQuantity(newQuantity);
    }

    @Test
    void shouldDecreaseStock() {
        final var vegetable = createTestVegetable(1L);
        final var decreaseQuantity = 10;

        when(vegetableRepository.findById(1L)).thenReturn(Optional.of(vegetable));
        when(vegetableRepository.save(any(Vegetable.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final var result = vegetableService.decreaseStock(1L, decreaseQuantity);

        assertThat(result.getStockQuantity()).isEqualTo(90);
    }

    @Test
    void shouldThrowWhenDecreasingStockBeyondAvailable() {
        final var vegetable = createTestVegetable(1L);

        when(vegetableRepository.findById(1L)).thenReturn(Optional.of(vegetable));

        assertThatThrownBy(() -> vegetableService.decreaseStock(1L, 150))
                .isInstanceOf(InsufficientStockException.class);
    }

    @Test
    void shouldIncreaseStock() {
        final var vegetable = createTestVegetable(1L);
        final var increaseQuantity = 50;

        when(vegetableRepository.findById(1L)).thenReturn(Optional.of(vegetable));
        when(vegetableRepository.save(any(Vegetable.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final var result = vegetableService.increaseStock(1L, increaseQuantity);

        assertThat(result.getStockQuantity()).isEqualTo(150);
    }

    @Test
    void shouldDeleteVegetable() {
        final var vegetable = createTestVegetable(1L);
        when(vegetableRepository.findById(1L)).thenReturn(Optional.of(vegetable));

        vegetableService.deleteById(1L);

        verify(vegetableRepository).deleteById(1L);
    }

    @Test
    void shouldThrowWhenDeletingNonExistentVegetable() {
        when(vegetableRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> vegetableService.deleteById(99L))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Vegetable not found");

        verify(vegetableRepository, never()).deleteById(any());
    }

    private Vegetable createTestVegetable(final Long id) {
        final var now = LocalDateTime.now();
        return Vegetable.reconstitute(id, "Spinach", "Fresh organic spinach", Money.of(2.99), 100, 1L, now, now);
    }

    private Category createTestCategory() {
        final var now = LocalDateTime.now();
        return Category.reconstitute(1L, "Leafy Greens", "Fresh leafy vegetables", now, now);
    }
}
