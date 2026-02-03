package com.construo.vegetableshop.api.controller;

import com.construo.vegetableshop.api.dto.request.CreateOrderRequest;
import com.construo.vegetableshop.api.dto.request.OrderItemRequest;
import com.construo.vegetableshop.api.dto.response.OrderResponse;
import com.construo.vegetableshop.api.mapper.OrderApiMapper;
import com.construo.vegetableshop.application.service.OrderService;
import com.construo.vegetableshop.application.service.VegetableService;
import com.construo.vegetableshop.domain.exception.EntityNotFoundException;
import com.construo.vegetableshop.domain.model.Order;
import com.construo.vegetableshop.domain.model.OrderItem;
import com.construo.vegetableshop.domain.model.Vegetable;
import com.construo.vegetableshop.domain.valueobject.OrderStatus;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;
    private final VegetableService vegetableService;
    private final OrderApiMapper orderApiMapper;

    public OrderController(
            final OrderService orderService,
            final VegetableService vegetableService,
            final OrderApiMapper orderApiMapper) {
        this.orderService = orderService;
        this.vegetableService = vegetableService;
        this.orderApiMapper = orderApiMapper;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody final CreateOrderRequest request) {
        final List<OrderItem> orderItems = new ArrayList<>();
        for (final OrderItemRequest itemRequest : request.items()) {
            final Vegetable vegetable = vegetableService.findById(itemRequest.vegetableId())
                    .orElseThrow(() -> new EntityNotFoundException("Vegetable", itemRequest.vegetableId()));
            final OrderItem item = orderService.createOrderItem(
                    vegetable.getId(),
                    vegetable.getName(),
                    itemRequest.quantity(),
                    vegetable.getPrice()
            );
            orderItems.add(item);
        }
        final Order order = orderService.createOrder(request.userId(), orderItems);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderApiMapper.toResponse(order));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders(
            @RequestParam(required = false) final Long userId,
            @RequestParam(required = false) final OrderStatus status) {
        final List<Order> orders;
        if (userId != null) {
            orders = orderService.findByUserId(userId);
        } else if (status != null) {
            orders = orderService.findByStatus(status);
        } else {
            orders = orderService.findAll();
        }
        final List<OrderResponse> responses = orders.stream()
                .map(orderApiMapper::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable final Long id) {
        final Order order = orderService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order", id));
        return ResponseEntity.ok(orderApiMapper.toResponse(order));
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<OrderResponse> confirmOrder(@PathVariable final Long id) {
        final Order order = orderService.confirmOrder(id);
        return ResponseEntity.ok(orderApiMapper.toResponse(order));
    }

    @PostMapping("/{id}/process")
    public ResponseEntity<OrderResponse> processOrder(@PathVariable final Long id) {
        final Order order = orderService.processOrder(id);
        return ResponseEntity.ok(orderApiMapper.toResponse(order));
    }

    @PostMapping("/{id}/ship")
    public ResponseEntity<OrderResponse> shipOrder(@PathVariable final Long id) {
        final Order order = orderService.shipOrder(id);
        return ResponseEntity.ok(orderApiMapper.toResponse(order));
    }

    @PostMapping("/{id}/deliver")
    public ResponseEntity<OrderResponse> deliverOrder(@PathVariable final Long id) {
        final Order order = orderService.deliverOrder(id);
        return ResponseEntity.ok(orderApiMapper.toResponse(order));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable final Long id) {
        final Order order = orderService.cancelOrder(id);
        return ResponseEntity.ok(orderApiMapper.toResponse(order));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable final Long id) {
        orderService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
