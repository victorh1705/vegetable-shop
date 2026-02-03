package com.construo.vegetableshop.domain.repository;

import com.construo.vegetableshop.domain.model.Order;
import com.construo.vegetableshop.domain.valueobject.OrderStatus;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(Long id);

    List<Order> findAll();

    List<Order> findByUserId(Long userId);

    List<Order> findByStatus(OrderStatus status);

    void deleteById(Long id);
}
