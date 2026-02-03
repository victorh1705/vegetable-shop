package com.construo.vegetableshop.infrastructure.persistence.adapter;

import com.construo.vegetableshop.domain.exception.EntityNotFoundException;
import com.construo.vegetableshop.domain.model.Order;
import com.construo.vegetableshop.domain.repository.OrderRepository;
import com.construo.vegetableshop.domain.valueobject.OrderStatus;
import com.construo.vegetableshop.infrastructure.persistence.mapper.OrderMapper;
import com.construo.vegetableshop.infrastructure.persistence.repository.JpaOrderRepository;
import com.construo.vegetableshop.infrastructure.persistence.repository.JpaUserRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class OrderRepositoryAdapter implements OrderRepository {

    private final JpaOrderRepository jpaOrderRepository;
    private final JpaUserRepository jpaUserRepository;
    private final OrderMapper orderMapper;

    public OrderRepositoryAdapter(final JpaOrderRepository jpaOrderRepository,
                                  final JpaUserRepository jpaUserRepository,
                                  final OrderMapper orderMapper) {
        this.jpaOrderRepository = jpaOrderRepository;
        this.jpaUserRepository = jpaUserRepository;
        this.orderMapper = orderMapper;
    }

    @Override
    public Order save(final Order order) {
        final var user = jpaUserRepository.findById(order.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User", order.getUserId()));
        final var entity = orderMapper.toEntity(order, user);
        final var savedEntity = jpaOrderRepository.save(entity);
        return orderMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Order> findById(final Long id) {
        return jpaOrderRepository.findById(id)
                .map(orderMapper::toDomain);
    }

    @Override
    public List<Order> findAll() {
        return jpaOrderRepository.findAll().stream()
                .map(orderMapper::toDomain)
                .toList();
    }

    @Override
    public List<Order> findByUserId(final Long userId) {
        return jpaOrderRepository.findByUserId(userId).stream()
                .map(orderMapper::toDomain)
                .toList();
    }

    @Override
    public List<Order> findByStatus(final OrderStatus status) {
        return jpaOrderRepository.findByStatus(status).stream()
                .map(orderMapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(final Long id) {
        jpaOrderRepository.deleteById(id);
    }
}
