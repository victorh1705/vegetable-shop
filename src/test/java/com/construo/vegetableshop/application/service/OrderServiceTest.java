package com.construo.vegetableshop.application.service;

import com.construo.vegetableshop.application.exception.ValidationException;
import com.construo.vegetableshop.application.validation.OrderValidator;
import com.construo.vegetableshop.domain.model.Order;
import com.construo.vegetableshop.domain.model.OrderItem;
import com.construo.vegetableshop.domain.model.User;
import com.construo.vegetableshop.domain.repository.OrderRepository;
import com.construo.vegetableshop.domain.repository.UserRepository;
import com.construo.vegetableshop.domain.valueobject.Money;
import com.construo.vegetableshop.domain.valueobject.OrderStatus;
import com.construo.vegetableshop.domain.valueobject.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderValidator orderValidator;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, userRepository, orderValidator);
    }

    @Test
    void shouldCreateOrder() {
        final var userId = 1L;
        final var items = List.of(createTestOrderItem());

        when(userRepository.findById(userId)).thenReturn(Optional.of(createTestUser()));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            final var order = invocation.getArgument(0, Order.class);
            return Order.reconstitute(1L, order.getUserId(), order.getItems(),
                    order.getStatus(), order.getCreatedAt(), order.getUpdatedAt());
        });

        final var result = orderService.createOrder(userId, items);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(result.getStatus()).isEqualTo(OrderStatus.PENDING);
        verify(orderValidator).validateCreate(userId, items);
    }

    @Test
    void shouldThrowWhenCreatingOrderWithNonExistentUser() {
        final var userId = 99L;
        final var items = List.of(createTestOrderItem());

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.createOrder(userId, items))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("User not found");

        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenValidationFails() {
        doThrow(new ValidationException("User ID cannot be null"))
                .when(orderValidator).validateCreate(null, List.of());

        assertThatThrownBy(() -> orderService.createOrder(null, List.of()))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("User ID cannot be null");
    }

    @Test
    void shouldCreateOrderItem() {
        final var vegetableId = 1L;
        final var vegetableName = "Spinach";
        final var quantity = 2;
        final var unitPrice = Money.of(2.99);

        final var result = orderService.createOrderItem(vegetableId, vegetableName, quantity, unitPrice);

        assertThat(result.getVegetableId()).isEqualTo(vegetableId);
        assertThat(result.getVegetableName()).isEqualTo(vegetableName);
        assertThat(result.getQuantity()).isEqualTo(quantity);
        assertThat(result.getUnitPrice()).isEqualTo(unitPrice);
        verify(orderValidator).validateOrderItem(vegetableId, vegetableName, quantity, unitPrice);
    }

    @Test
    void shouldFindOrderById() {
        final var order = createTestOrder(1L, OrderStatus.PENDING);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        final var result = orderService.findById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(1L);
    }

    @Test
    void shouldReturnEmptyWhenOrderNotFound() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        final var result = orderService.findById(99L);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindAllOrders() {
        final var orders = List.of(createTestOrder(1L, OrderStatus.PENDING), createTestOrder(2L, OrderStatus.CONFIRMED));
        when(orderRepository.findAll()).thenReturn(orders);

        final var result = orderService.findAll();

        assertThat(result).hasSize(2);
    }

    @Test
    void shouldFindOrdersByUserId() {
        final var userId = 1L;
        final var orders = List.of(createTestOrder(1L, OrderStatus.PENDING));
        when(orderRepository.findByUserId(userId)).thenReturn(orders);

        final var result = orderService.findByUserId(userId);

        assertThat(result).hasSize(1);
    }

    @Test
    void shouldFindOrdersByStatus() {
        final var status = OrderStatus.PENDING;
        final var orders = List.of(createTestOrder(1L, status));
        when(orderRepository.findByStatus(status)).thenReturn(orders);

        final var result = orderService.findByStatus(status);

        assertThat(result).hasSize(1);
    }

    @Test
    void shouldConfirmOrder() {
        final var order = createTestOrder(1L, OrderStatus.PENDING);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final var result = orderService.confirmOrder(1L);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
    }

    @Test
    void shouldThrowWhenConfirmingNonExistentOrder() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.confirmOrder(99L))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Order not found");
    }

    @Test
    void shouldProcessOrder() {
        final var order = createTestOrder(1L, OrderStatus.CONFIRMED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final var result = orderService.processOrder(1L);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.PROCESSING);
    }

    @Test
    void shouldShipOrder() {
        final var order = createTestOrder(1L, OrderStatus.PROCESSING);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final var result = orderService.shipOrder(1L);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.SHIPPED);
    }

    @Test
    void shouldDeliverOrder() {
        final var order = createTestOrder(1L, OrderStatus.SHIPPED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final var result = orderService.deliverOrder(1L);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.DELIVERED);
    }

    @Test
    void shouldCancelOrder() {
        final var order = createTestOrder(1L, OrderStatus.PENDING);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final var result = orderService.cancelOrder(1L);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void shouldThrowWhenCancellingShippedOrder() {
        final var order = createTestOrder(1L, OrderStatus.SHIPPED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancelOrder(1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Cannot cancel an order that has been shipped or delivered");
    }

    @Test
    void shouldDeleteOrder() {
        final var order = createTestOrder(1L, OrderStatus.PENDING);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.deleteById(1L);

        verify(orderRepository).deleteById(1L);
    }

    @Test
    void shouldThrowWhenDeletingNonExistentOrder() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.deleteById(99L))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Order not found");

        verify(orderRepository, never()).deleteById(any());
    }

    private Order createTestOrder(final Long id, final OrderStatus status) {
        final var now = LocalDateTime.now();
        final var items = List.of(createTestOrderItem());
        return Order.reconstitute(id, 1L, items, status, now, now);
    }

    private OrderItem createTestOrderItem() {
        return OrderItem.reconstitute(1L, 1L, "Spinach", 2, Money.of(2.99));
    }

    private User createTestUser() {
        final var now = LocalDateTime.now();
        return User.reconstitute(1L, "test@example.com", "Test User", "hashedPassword", UserRole.CUSTOMER, now, now);
    }
}
