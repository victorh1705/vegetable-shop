package com.construo.vegetableshop.infrastructure.persistence.repository;

import com.construo.vegetableshop.domain.valueobject.OrderStatus;
import com.construo.vegetableshop.infrastructure.persistence.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaOrderRepository extends JpaRepository<OrderEntity, Long> {

    List<OrderEntity> findByUserId(Long userId);

    List<OrderEntity> findByStatus(OrderStatus status);
}
