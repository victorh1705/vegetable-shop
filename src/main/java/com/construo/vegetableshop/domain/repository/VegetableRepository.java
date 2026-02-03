package com.construo.vegetableshop.domain.repository;

import com.construo.vegetableshop.domain.model.Vegetable;

import java.util.List;
import java.util.Optional;

public interface VegetableRepository {

    Vegetable save(Vegetable vegetable);

    Optional<Vegetable> findById(Long id);

    List<Vegetable> findAll();

    List<Vegetable> findByCategoryId(Long categoryId);

    List<Vegetable> findInStock();

    void deleteById(Long id);
}
