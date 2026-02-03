package com.construo.vegetableshop.application.service;

import com.construo.vegetableshop.application.exception.ValidationException;
import com.construo.vegetableshop.application.validation.OrderValidator;
import com.construo.vegetableshop.domain.model.Order;
import com.construo.vegetableshop.domain.model.OrderItem;
import com.construo.vegetableshop.domain.repository.OrderRepository;
import com.construo.vegetableshop.domain.repository.UserRepository;
import com.construo.vegetableshop.domain.valueobject.Money;
import com.construo.vegetableshop.domain.valueobject.OrderStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderValidator orderValidator;

    public OrderService(final OrderRepository orderRepository,
                       final UserRepository userRepository,
                       final OrderValidator orderValidator) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.orderValidator = orderValidator;
    }

    public Order createOrder(final Long userId, final List<OrderItem> items) {
        orderValidator.validateCreate(userId, items);

        if (userRepository.findById(userId).isEmpty()) {
            throw new ValidationException("User not found");
        }

        final var order = Order.create(userId, items);
        return orderRepository.save(order);
    }

    public OrderItem createOrderItem(final Long vegetableId,
                                     final String vegetableName,
                                     final int quantity,
                                     final Money unitPrice) {
        orderValidator.validateOrderItem(vegetableId, vegetableName, quantity, unitPrice);
        return OrderItem.create(vegetableId, vegetableName, quantity, unitPrice);
    }

    @Transactional(readOnly = true)
    public Optional<Order> findById(final Long id) {
        return orderRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Order> findByUserId(final Long userId) {
        return orderRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<Order> findByStatus(final OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    public Order confirmOrder(final Long id) {
        final var order = orderRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Order not found"));

        final var confirmedOrder = order.confirm();
        return orderRepository.save(confirmedOrder);
    }

    public Order processOrder(final Long id) {
        final var order = orderRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Order not found"));

        final var processedOrder = order.process();
        return orderRepository.save(processedOrder);
    }

    public Order shipOrder(final Long id) {
        final var order = orderRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Order not found"));

        final var shippedOrder = order.ship();
        return orderRepository.save(shippedOrder);
    }

    public Order deliverOrder(final Long id) {
        final var order = orderRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Order not found"));

        final var deliveredOrder = order.deliver();
        return orderRepository.save(deliveredOrder);
    }

    public Order cancelOrder(final Long id) {
        final var order = orderRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Order not found"));

        final var cancelledOrder = order.cancel();
        return orderRepository.save(cancelledOrder);
    }

    public void deleteById(final Long id) {
        if (orderRepository.findById(id).isEmpty()) {
            throw new ValidationException("Order not found");
        }
        orderRepository.deleteById(id);
    }
}
