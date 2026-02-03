package com.construo.vegetableshop.infrastructure.persistence.adapter;

import com.construo.vegetableshop.IntegrationTestBase;
import com.construo.vegetableshop.TestDataFactory;
import com.construo.vegetableshop.domain.repository.CategoryRepository;
import com.construo.vegetableshop.domain.repository.VegetableRepository;
import com.construo.vegetableshop.domain.valueobject.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class VegetableRepositoryIntegrationTest extends IntegrationTestBase {

    @Autowired
    private VegetableRepository vegetableRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private Long categoryId;

    @BeforeEach
    void setUp() {
        final var category = TestDataFactory.createCategory();
        final var savedCategory = categoryRepository.save(category);
        categoryId = savedCategory.getId();
    }

    @Test
    void shouldSaveAndFindVegetable() {
        final var vegetable = TestDataFactory.createVegetable(categoryId);

        final var savedVegetable = vegetableRepository.save(vegetable);

        assertThat(savedVegetable.getId()).isNotNull();
        assertThat(savedVegetable.getName()).isEqualTo(vegetable.getName());
        assertThat(savedVegetable.getPrice()).isEqualTo(vegetable.getPrice());
        assertThat(savedVegetable.getStockQuantity()).isEqualTo(vegetable.getStockQuantity());
        assertThat(savedVegetable.getCategoryId()).isEqualTo(categoryId);
    }

    @Test
    void shouldFindVegetableById() {
        final var vegetable = TestDataFactory.createVegetable(categoryId);
        final var savedVegetable = vegetableRepository.save(vegetable);

        final var foundVegetable = vegetableRepository.findById(savedVegetable.getId());

        assertThat(foundVegetable).isPresent();
        assertThat(foundVegetable.get().getName()).isEqualTo(vegetable.getName());
    }

    @Test
    void shouldReturnEmptyWhenVegetableNotFound() {
        final var foundVegetable = vegetableRepository.findById(999L);

        assertThat(foundVegetable).isEmpty();
    }

    @Test
    void shouldFindAllVegetables() {
        final var vegetable1 = TestDataFactory.createVegetable("Spinach", Money.of(2.99), 100, categoryId);
        final var vegetable2 = TestDataFactory.createVegetable("Kale", Money.of(3.49), 50, categoryId);
        vegetableRepository.save(vegetable1);
        vegetableRepository.save(vegetable2);

        final var vegetables = vegetableRepository.findAll();

        assertThat(vegetables).hasSize(2);
    }

    @Test
    void shouldFindVegetablesByCategoryId() {
        final var anotherCategory = categoryRepository.save(TestDataFactory.createCategory("Root Vegetables"));

        final var vegetable1 = TestDataFactory.createVegetable("Spinach", Money.of(2.99), 100, categoryId);
        final var vegetable2 = TestDataFactory.createVegetable("Carrot", Money.of(1.99), 200, anotherCategory.getId());
        vegetableRepository.save(vegetable1);
        vegetableRepository.save(vegetable2);

        final var vegetables = vegetableRepository.findByCategoryId(categoryId);

        assertThat(vegetables).hasSize(1);
        assertThat(vegetables.get(0).getName()).isEqualTo("Spinach");
    }

    @Test
    void shouldFindVegetablesInStock() {
        final var inStock = TestDataFactory.createVegetable("Spinach", Money.of(2.99), 100, categoryId);
        final var outOfStock = TestDataFactory.createVegetable("Kale", Money.of(3.49), 0, categoryId);
        vegetableRepository.save(inStock);
        vegetableRepository.save(outOfStock);

        final var vegetables = vegetableRepository.findInStock();

        assertThat(vegetables).hasSize(1);
        assertThat(vegetables.get(0).getName()).isEqualTo("Spinach");
    }

    @Test
    void shouldDeleteVegetable() {
        final var vegetable = TestDataFactory.createVegetable(categoryId);
        final var savedVegetable = vegetableRepository.save(vegetable);

        vegetableRepository.deleteById(savedVegetable.getId());

        final var foundVegetable = vegetableRepository.findById(savedVegetable.getId());
        assertThat(foundVegetable).isEmpty();
    }

    @Test
    void shouldUpdateVegetablePrice() {
        final var vegetable = TestDataFactory.createVegetable(categoryId);
        final var savedVegetable = vegetableRepository.save(vegetable);

        final var updatedVegetable = savedVegetable.withPrice(Money.of(5.99));
        final var result = vegetableRepository.save(updatedVegetable);

        assertThat(result.getPrice()).isEqualTo(Money.of(5.99));
        assertThat(result.getId()).isEqualTo(savedVegetable.getId());
    }

    @Test
    void shouldUpdateVegetableStock() {
        final var vegetable = TestDataFactory.createVegetable(categoryId);
        final var savedVegetable = vegetableRepository.save(vegetable);

        final var updatedVegetable = savedVegetable.decreaseStock(10);
        final var result = vegetableRepository.save(updatedVegetable);

        assertThat(result.getStockQuantity()).isEqualTo(90);
    }
}
