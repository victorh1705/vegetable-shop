package com.construo.vegetableshop;

import com.construo.vegetableshop.domain.model.Category;
import com.construo.vegetableshop.domain.model.Order;
import com.construo.vegetableshop.domain.model.OrderItem;
import com.construo.vegetableshop.domain.model.User;
import com.construo.vegetableshop.domain.model.Vegetable;
import com.construo.vegetableshop.domain.valueobject.Money;
import com.construo.vegetableshop.domain.valueobject.UserRole;

import java.util.List;

public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static User createUser() {
        return User.create("test@example.com", "Test User", "hashedPassword123", UserRole.CUSTOMER);
    }

    public static User createUser(final String email, final String name) {
        return User.create(email, name, "hashedPassword123", UserRole.CUSTOMER);
    }

    public static User createAdminUser() {
        return User.create("admin@example.com", "Admin User", "hashedPassword123", UserRole.ADMIN);
    }

    public static Category createCategory() {
        return Category.create("Leafy Greens", "Fresh leafy vegetables");
    }

    public static Category createCategory(final String name) {
        return Category.create(name, "Description for " + name);
    }

    public static Vegetable createVegetable(final Long categoryId) {
        return Vegetable.create("Spinach", "Fresh organic spinach", Money.of(2.99), 100, categoryId);
    }

    public static Vegetable createVegetable(final String name, final Money price, final int stock, final Long categoryId) {
        return Vegetable.create(name, "Description for " + name, price, stock, categoryId);
    }

    public static OrderItem createOrderItem(final Long vegetableId) {
        return OrderItem.create(vegetableId, "Spinach", 2, Money.of(2.99));
    }

    public static OrderItem createOrderItem(final Long vegetableId, final String name, final int quantity, final Money price) {
        return OrderItem.create(vegetableId, name, quantity, price);
    }

    public static Order createOrder(final Long userId, final Long vegetableId) {
        final var item = createOrderItem(vegetableId);
        return Order.create(userId, List.of(item));
    }

    public static Order createOrder(final Long userId, final List<OrderItem> items) {
        return Order.create(userId, items);
    }
}
