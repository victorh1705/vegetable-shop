package com.construo.vegetableshop.api.controller;

import com.construo.vegetableshop.api.ApiTestBase;
import com.construo.vegetableshop.api.dto.request.CreateOrderRequest;
import com.construo.vegetableshop.api.dto.request.OrderItemRequest;
import com.construo.vegetableshop.domain.model.Category;
import com.construo.vegetableshop.domain.model.Order;
import com.construo.vegetableshop.domain.model.User;
import com.construo.vegetableshop.domain.model.Vegetable;
import com.construo.vegetableshop.domain.repository.CategoryRepository;
import com.construo.vegetableshop.domain.repository.OrderRepository;
import com.construo.vegetableshop.domain.repository.UserRepository;
import com.construo.vegetableshop.domain.repository.VegetableRepository;
import com.construo.vegetableshop.domain.valueobject.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static com.construo.vegetableshop.TestDataFactory.createCategory;
import static com.construo.vegetableshop.TestDataFactory.createOrder;
import static com.construo.vegetableshop.TestDataFactory.createUser;
import static com.construo.vegetableshop.TestDataFactory.createVegetable;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OrderControllerIntegrationTest extends ApiTestBase {

    private static final String BASE_URL = "/api/v1/orders";

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VegetableRepository vegetableRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private User savedUser;
    private Vegetable savedVegetable;

    @BeforeEach
    void setUp() {
        savedUser = userRepository.save(createUser());
        final Category category = categoryRepository.save(createCategory());
        savedVegetable = vegetableRepository.save(createVegetable(category.getId()));
    }

    @Test
    void shouldCreateOrder() throws Exception {
        final var itemRequest = new OrderItemRequest(savedVegetable.getId(), 3);
        final var request = new CreateOrderRequest(savedUser.getId(), List.of(itemRequest));

        performPost(BASE_URL, request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.userId", is(savedUser.getId().intValue())))
                .andExpect(jsonPath("$.status", is("PENDING")))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].vegetableId", is(savedVegetable.getId().intValue())))
                .andExpect(jsonPath("$.items[0].vegetableName", is(savedVegetable.getName())))
                .andExpect(jsonPath("$.items[0].quantity", is(3)))
                .andExpect(jsonPath("$.totalItems", is(3)))
                .andExpect(jsonPath("$.cancellable", is(true)));
    }

    @Test
    void shouldReturnValidationErrorWhenCreatingOrderWithNoItems() throws Exception {
        final var request = new CreateOrderRequest(savedUser.getId(), List.of());

        performPost(BASE_URL, request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    void shouldGetAllOrders() throws Exception {
        orderRepository.save(createOrder(savedUser.getId(), savedVegetable.getId()));
        orderRepository.save(createOrder(savedUser.getId(), savedVegetable.getId()));

        performGet(BASE_URL)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void shouldGetOrdersByUserId() throws Exception {
        final var otherUser = userRepository.save(createUser("other@example.com", "Other User"));
        orderRepository.save(createOrder(savedUser.getId(), savedVegetable.getId()));
        orderRepository.save(createOrder(otherUser.getId(), savedVegetable.getId()));

        mockMvc.perform(getWithParams(BASE_URL).param("userId", savedUser.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void shouldGetOrdersByStatus() throws Exception {
        final var pendingOrder = orderRepository.save(createOrder(savedUser.getId(), savedVegetable.getId()));
        final var confirmedOrder = orderRepository.save(createOrder(savedUser.getId(), savedVegetable.getId()));
        orderRepository.save(confirmedOrder.confirm());

        mockMvc.perform(getWithParams(BASE_URL).param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(pendingOrder.getId().intValue())));
    }

    @Test
    void shouldGetOrderById() throws Exception {
        final var savedOrder = orderRepository.save(createOrder(savedUser.getId(), savedVegetable.getId()));

        performGet(BASE_URL + "/" + savedOrder.getId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(savedOrder.getId().intValue())));
    }

    @Test
    void shouldReturnNotFoundForNonExistentOrder() throws Exception {
        performGet(BASE_URL + "/999")
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldConfirmOrder() throws Exception {
        final var savedOrder = orderRepository.save(createOrder(savedUser.getId(), savedVegetable.getId()));

        performPost(BASE_URL + "/" + savedOrder.getId() + "/confirm", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CONFIRMED")));
    }

    @Test
    void shouldProcessOrder() throws Exception {
        final var savedOrder = orderRepository.save(createOrder(savedUser.getId(), savedVegetable.getId()).confirm());

        performPost(BASE_URL + "/" + savedOrder.getId() + "/process", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("PROCESSING")));
    }

    @Test
    void shouldShipOrder() throws Exception {
        final var savedOrder = orderRepository.save(createOrder(savedUser.getId(), savedVegetable.getId()).confirm().process());

        performPost(BASE_URL + "/" + savedOrder.getId() + "/ship", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("SHIPPED")));
    }

    @Test
    void shouldDeliverOrder() throws Exception {
        final var savedOrder = orderRepository.save(createOrder(savedUser.getId(), savedVegetable.getId()).confirm().process().ship());

        performPost(BASE_URL + "/" + savedOrder.getId() + "/deliver", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("DELIVERED")));
    }

    @Test
    void shouldCancelOrder() throws Exception {
        final var savedOrder = orderRepository.save(createOrder(savedUser.getId(), savedVegetable.getId()));

        performPost(BASE_URL + "/" + savedOrder.getId() + "/cancel", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CANCELLED")))
                .andExpect(jsonPath("$.cancellable", is(false)));
    }

    @Test
    void shouldReturnConflictWhenCancellingShippedOrder() throws Exception {
        final var shippedOrder = orderRepository.save(createOrder(savedUser.getId(), savedVegetable.getId()).confirm().process().ship());

        performPost(BASE_URL + "/" + shippedOrder.getId() + "/cancel", null)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }

    @Test
    void shouldReturnConflictOnInvalidStatusTransition() throws Exception {
        final var savedOrder = orderRepository.save(createOrder(savedUser.getId(), savedVegetable.getId()));

        performPost(BASE_URL + "/" + savedOrder.getId() + "/ship", null)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }

    @Test
    void shouldFollowFullOrderWorkflow() throws Exception {
        final var itemRequest = new OrderItemRequest(savedVegetable.getId(), 2);
        final var request = new CreateOrderRequest(savedUser.getId(), List.of(itemRequest));

        final var createResult = performPost(BASE_URL, request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("PENDING")))
                .andReturn();

        final var orderId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        performPost(BASE_URL + "/" + orderId + "/confirm", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CONFIRMED")));

        performPost(BASE_URL + "/" + orderId + "/process", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("PROCESSING")));

        performPost(BASE_URL + "/" + orderId + "/ship", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("SHIPPED")))
                .andExpect(jsonPath("$.cancellable", is(false)));

        performPost(BASE_URL + "/" + orderId + "/deliver", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("DELIVERED")));
    }

    @Test
    void shouldDeleteOrder() throws Exception {
        final var savedOrder = orderRepository.save(createOrder(savedUser.getId(), savedVegetable.getId()));

        performDelete(BASE_URL + "/" + savedOrder.getId())
                .andExpect(status().isNoContent());

        performGet(BASE_URL + "/" + savedOrder.getId())
                .andExpect(status().isNotFound());
    }
}
