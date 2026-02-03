package com.construo.vegetableshop.infrastructure.persistence.adapter;

import com.construo.vegetableshop.domain.exception.EntityNotFoundException;
import com.construo.vegetableshop.domain.model.Vegetable;
import com.construo.vegetableshop.domain.repository.VegetableRepository;
import com.construo.vegetableshop.infrastructure.persistence.mapper.VegetableMapper;
import com.construo.vegetableshop.infrastructure.persistence.repository.JpaCategoryRepository;
import com.construo.vegetableshop.infrastructure.persistence.repository.JpaVegetableRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class VegetableRepositoryAdapter implements VegetableRepository {

    private final JpaVegetableRepository jpaVegetableRepository;
    private final JpaCategoryRepository jpaCategoryRepository;
    private final VegetableMapper vegetableMapper;

    public VegetableRepositoryAdapter(final JpaVegetableRepository jpaVegetableRepository,
                                      final JpaCategoryRepository jpaCategoryRepository,
                                      final VegetableMapper vegetableMapper) {
        this.jpaVegetableRepository = jpaVegetableRepository;
        this.jpaCategoryRepository = jpaCategoryRepository;
        this.vegetableMapper = vegetableMapper;
    }

    @Override
    public Vegetable save(final Vegetable vegetable) {
        final var category = jpaCategoryRepository.findById(vegetable.getCategoryId())
                .orElseThrow(() -> new EntityNotFoundException("Category", vegetable.getCategoryId()));
        final var entity = vegetableMapper.toEntity(vegetable, category);
        final var savedEntity = jpaVegetableRepository.save(entity);
        return vegetableMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Vegetable> findById(final Long id) {
        return jpaVegetableRepository.findById(id)
                .map(vegetableMapper::toDomain);
    }

    @Override
    public List<Vegetable> findAll() {
        return jpaVegetableRepository.findAll().stream()
                .map(vegetableMapper::toDomain)
                .toList();
    }

    @Override
    public List<Vegetable> findByCategoryId(final Long categoryId) {
        return jpaVegetableRepository.findByCategoryId(categoryId).stream()
                .map(vegetableMapper::toDomain)
                .toList();
    }

    @Override
    public List<Vegetable> findInStock() {
        return jpaVegetableRepository.findInStock().stream()
                .map(vegetableMapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(final Long id) {
        jpaVegetableRepository.deleteById(id);
    }
}
