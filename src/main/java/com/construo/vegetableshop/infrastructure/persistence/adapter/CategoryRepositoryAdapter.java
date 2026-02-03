package com.construo.vegetableshop.infrastructure.persistence.adapter;

import com.construo.vegetableshop.domain.model.Category;
import com.construo.vegetableshop.domain.repository.CategoryRepository;
import com.construo.vegetableshop.infrastructure.persistence.mapper.CategoryMapper;
import com.construo.vegetableshop.infrastructure.persistence.repository.JpaCategoryRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class CategoryRepositoryAdapter implements CategoryRepository {

    private final JpaCategoryRepository jpaCategoryRepository;
    private final CategoryMapper categoryMapper;

    public CategoryRepositoryAdapter(final JpaCategoryRepository jpaCategoryRepository,
                                     final CategoryMapper categoryMapper) {
        this.jpaCategoryRepository = jpaCategoryRepository;
        this.categoryMapper = categoryMapper;
    }

    @Override
    public Category save(final Category category) {
        final var entity = categoryMapper.toEntity(category);
        final var savedEntity = jpaCategoryRepository.save(entity);
        return categoryMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Category> findById(final Long id) {
        return jpaCategoryRepository.findById(id)
                .map(categoryMapper::toDomain);
    }

    @Override
    public Optional<Category> findByName(final String name) {
        return jpaCategoryRepository.findByName(name)
                .map(categoryMapper::toDomain);
    }

    @Override
    public List<Category> findAll() {
        return jpaCategoryRepository.findAll().stream()
                .map(categoryMapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(final Long id) {
        jpaCategoryRepository.deleteById(id);
    }

    @Override
    public boolean existsByName(final String name) {
        return jpaCategoryRepository.existsByName(name);
    }
}
