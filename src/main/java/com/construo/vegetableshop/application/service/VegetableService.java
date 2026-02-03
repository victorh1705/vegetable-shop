package com.construo.vegetableshop.application.service;

import com.construo.vegetableshop.application.exception.ValidationException;
import com.construo.vegetableshop.application.validation.VegetableValidator;
import com.construo.vegetableshop.domain.model.Vegetable;
import com.construo.vegetableshop.domain.repository.CategoryRepository;
import com.construo.vegetableshop.domain.repository.VegetableRepository;
import com.construo.vegetableshop.domain.valueobject.Money;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class VegetableService {

    private final VegetableRepository vegetableRepository;
    private final CategoryRepository categoryRepository;
    private final VegetableValidator vegetableValidator;

    public VegetableService(final VegetableRepository vegetableRepository,
                           final CategoryRepository categoryRepository,
                           final VegetableValidator vegetableValidator) {
        this.vegetableRepository = vegetableRepository;
        this.categoryRepository = categoryRepository;
        this.vegetableValidator = vegetableValidator;
    }

    public Vegetable createVegetable(final String name,
                                     final String description,
                                     final Money price,
                                     final int stockQuantity,
                                     final Long categoryId) {
        vegetableValidator.validateCreate(name, price, stockQuantity, categoryId);

        if (categoryRepository.findById(categoryId).isEmpty()) {
            throw new ValidationException("Category not found");
        }

        final var vegetable = Vegetable.create(name, description, price, stockQuantity, categoryId);
        return vegetableRepository.save(vegetable);
    }

    @Transactional(readOnly = true)
    public Optional<Vegetable> findById(final Long id) {
        return vegetableRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Vegetable> findAll() {
        return vegetableRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Vegetable> findByCategoryId(final Long categoryId) {
        return vegetableRepository.findByCategoryId(categoryId);
    }

    @Transactional(readOnly = true)
    public List<Vegetable> findInStock() {
        return vegetableRepository.findInStock();
    }

    public Vegetable updatePrice(final Long id, final Money newPrice) {
        vegetableValidator.validateUpdatePrice(newPrice);

        final var vegetable = vegetableRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Vegetable not found"));

        final var updatedVegetable = vegetable.withPrice(newPrice);
        return vegetableRepository.save(updatedVegetable);
    }

    public Vegetable updateStockQuantity(final Long id, final int newQuantity) {
        vegetableValidator.validateUpdateStockQuantity(newQuantity);

        final var vegetable = vegetableRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Vegetable not found"));

        final var updatedVegetable = vegetable.withStockQuantity(newQuantity);
        return vegetableRepository.save(updatedVegetable);
    }

    public Vegetable decreaseStock(final Long id, final int quantity) {
        final var vegetable = vegetableRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Vegetable not found"));

        final var updatedVegetable = vegetable.decreaseStock(quantity);
        return vegetableRepository.save(updatedVegetable);
    }

    public Vegetable increaseStock(final Long id, final int quantity) {
        final var vegetable = vegetableRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Vegetable not found"));

        final var updatedVegetable = vegetable.increaseStock(quantity);
        return vegetableRepository.save(updatedVegetable);
    }

    public void deleteById(final Long id) {
        if (vegetableRepository.findById(id).isEmpty()) {
            throw new ValidationException("Vegetable not found");
        }
        vegetableRepository.deleteById(id);
    }
}
