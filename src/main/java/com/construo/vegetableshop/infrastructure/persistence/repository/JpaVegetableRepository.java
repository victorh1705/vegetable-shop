package com.construo.vegetableshop.infrastructure.persistence.repository;

import com.construo.vegetableshop.infrastructure.persistence.entity.VegetableEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaVegetableRepository extends JpaRepository<VegetableEntity, Long> {

    List<VegetableEntity> findByCategoryId(Long categoryId);

    @Query("SELECT v FROM VegetableEntity v WHERE v.stockQuantity > 0")
    List<VegetableEntity> findInStock();
}
