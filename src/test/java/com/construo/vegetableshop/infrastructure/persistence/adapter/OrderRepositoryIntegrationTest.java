package com.construo.vegetableshop.infrastructure.persistence.adapter;

import com.construo.vegetableshop.IntegrationTestBase;
import com.construo.vegetableshop.TestDataFactory;
import com.construo.vegetableshop.domain.model.OrderItem;
import com.construo.vegetableshop.domain.repository.CategoryRepository;
import com.construo.vegetableshop.domain.repository.OrderRepository;
import com.construo.vegetableshop.domain.repository.UserRepository;
import com.construo.vegetableshop.domain.repository.VegetableRepository;
import com.construo.vegetableshop.domain.valueobject.Money;
import com.construo.vegetableshop.domain.valueobject.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrderRepositoryIntegrationTest extends IntegrationTestBase {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private VegetableRepository vegetableRepository;

    private Long userId;
    private Long vegetableId;

    @BeforeEach
    void setUp() {
        final var user = TestDataFactory.createUser();
        final var savedUser = userRepository.save(user);
        userId = savedUser.getId();

        final var category = TestDataFactory.createCategory();
        final var savedCategory = categoryRepository.save(category);

        final var vegetable = TestDataFactory.createVegetable(savedCategory.getId());
        final var savedVegetable = vegetableRepository.save(vegetable);
        vegetableId = savedVegetable.getId();
    }

    @Test
    void shouldSaveAndFindOrder() {
        final var order = TestDataFactory.createOrder(userId, vegetableId);

        final var savedOrder = orderRepository.save(order);

        assertThat(savedOrder.getId()).isNotNull();
        assertThat(savedOrder.getUserId()).isEqualTo(userId);
        assertThat(savedOrder.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(savedOrder.getItems()).hasSize(1);
    }

    @Test
    void shouldFindOrderById() {
        final var order = TestDataFactory.createOrder(userId, vegetableId);
        final var savedOrder = orderRepository.save(order);

        final var foundOrder = orderRepository.findById(savedOrder.getId());

        assertThat(foundOrder).isPresent();
        assertThat(foundOrder.get().getUserId()).isEqualTo(userId);
        assertThat(foundOrder.get().getItems()).hasSize(1);
    }

    @Test
    void shouldReturnEmptyWhenOrderNotFound() {
        final var foundOrder = orderRepository.findById(999L);

        assertThat(foundOrder).isEmpty();
    }

    @Test
    void shouldFindAllOrders() {
        final var order1 = TestDataFactory.createOrder(userId, vegetableId);
        final var order2 = TestDataFactory.createOrder(userId, vegetableId);
        orderRepository.save(order1);
        orderRepository.save(order2);

        final var orders = orderRepository.findAll();

        assertThat(orders).hasSize(2);
    }

    @Test
    void shouldFindOrdersByUserId() {
        final var anotherUser = userRepository.save(TestDataFactory.createUser("another@example.com", "Another User"));

        final var order1 = TestDataFactory.createOrder(userId, vegetableId);
        final var order2 = TestDataFactory.createOrder(anotherUser.getId(), vegetableId);
        orderRepository.save(order1);
        orderRepository.save(order2);

        final var orders = orderRepository.findByUserId(userId);

        assertThat(orders).hasSize(1);
        assertThat(orders.get(0).getUserId()).isEqualTo(userId);
    }

    @Test
    void shouldFindOrdersByStatus() {
        final var order1 = TestDataFactory.createOrder(userId, vegetableId);
        final var order2 = TestDataFactory.createOrder(userId, vegetableId);
        orderRepository.save(order1);
        final var confirmedOrder = orderRepository.save(order2).confirm();
        orderRepository.save(confirmedOrder);

        final var pendingOrders = orderRepository.findByStatus(OrderStatus.PENDING);
        final var confirmedOrders = orderRepository.findByStatus(OrderStatus.CONFIRMED);

        assertThat(pendingOrders).hasSize(1);
        assertThat(confirmedOrders).hasSize(1);
    }

    @Test
    void shouldDeleteOrder() {
        final var order = TestDataFactory.createOrder(userId, vegetableId);
        final var savedOrder = orderRepository.save(order);

        orderRepository.deleteById(savedOrder.getId());

        final var foundOrder = orderRepository.findById(savedOrder.getId());
        assertThat(foundOrder).isEmpty();
    }

    @Test
    void shouldUpdateOrderStatus() {
        final var order = TestDataFactory.createOrder(userId, vegetableId);
        final var savedOrder = orderRepository.save(order);

        final var confirmedOrder = savedOrder.confirm();
        final var result = orderRepository.save(confirmedOrder);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(result.getId()).isEqualTo(savedOrder.getId());
    }

    @Test
    void shouldSaveOrderWithMultipleItems() {
        final var item1 = OrderItem.create(vegetableId, "Spinach", 2, Money.of(2.99));
        final var item2 = OrderItem.create(vegetableId, "Kale", 3, Money.of(3.49));
        final var order = TestDataFactory.createOrder(userId, List.of(item1, item2));

        final var savedOrder = orderRepository.save(order);

        assertThat(savedOrder.getItems()).hasSize(2);
        assertThat(savedOrder.getTotalItems()).isEqualTo(5);
    }

    @Test
    void shouldCalculateTotalPrice() {
        final var item1 = OrderItem.create(vegetableId, "Spinach", 2, Money.of(2.99));
        final var item2 = OrderItem.create(vegetableId, "Kale", 3, Money.of(3.49));
        final var order = TestDataFactory.createOrder(userId, List.of(item1, item2));

        final var savedOrder = orderRepository.save(order);

        final var expectedTotal = Money.of(2.99).multiply(2).add(Money.of(3.49).multiply(3));
        assertThat(savedOrder.getTotalPrice()).isEqualTo(expectedTotal);
    }
}
