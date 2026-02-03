package com.construo.vegetableshop.infrastructure.persistence.adapter;

import com.construo.vegetableshop.IntegrationTestBase;
import com.construo.vegetableshop.TestDataFactory;
import com.construo.vegetableshop.domain.repository.UserRepository;
import com.construo.vegetableshop.domain.valueobject.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class UserRepositoryIntegrationTest extends IntegrationTestBase {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldSaveAndFindUser() {
        final var user = TestDataFactory.createUser();

        final var savedUser = userRepository.save(user);

        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getEmail()).isEqualTo(user.getEmail());
        assertThat(savedUser.getName()).isEqualTo(user.getName());
        assertThat(savedUser.getRole()).isEqualTo(UserRole.CUSTOMER);
    }

    @Test
    void shouldFindUserById() {
        final var user = TestDataFactory.createUser();
        final var savedUser = userRepository.save(user);

        final var foundUser = userRepository.findById(savedUser.getId());

        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getEmail()).isEqualTo(user.getEmail());
    }

    @Test
    void shouldFindUserByEmail() {
        final var user = TestDataFactory.createUser();
        userRepository.save(user);

        final var foundUser = userRepository.findByEmail(user.getEmail());

        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getName()).isEqualTo(user.getName());
    }

    @Test
    void shouldReturnEmptyWhenUserNotFound() {
        final var foundUser = userRepository.findById(999L);

        assertThat(foundUser).isEmpty();
    }

    @Test
    void shouldFindAllUsers() {
        final var user1 = TestDataFactory.createUser("user1@example.com", "User One");
        final var user2 = TestDataFactory.createUser("user2@example.com", "User Two");
        userRepository.save(user1);
        userRepository.save(user2);

        final var users = userRepository.findAll();

        assertThat(users).hasSize(2);
    }

    @Test
    void shouldDeleteUser() {
        final var user = TestDataFactory.createUser();
        final var savedUser = userRepository.save(user);

        userRepository.deleteById(savedUser.getId());

        final var foundUser = userRepository.findById(savedUser.getId());
        assertThat(foundUser).isEmpty();
    }

    @Test
    void shouldCheckIfEmailExists() {
        final var user = TestDataFactory.createUser();
        userRepository.save(user);

        assertThat(userRepository.existsByEmail(user.getEmail())).isTrue();
        assertThat(userRepository.existsByEmail("nonexistent@example.com")).isFalse();
    }

    @Test
    void shouldUpdateUser() {
        final var user = TestDataFactory.createUser();
        final var savedUser = userRepository.save(user);

        final var updatedUser = savedUser.withName("Updated Name");
        final var result = userRepository.save(updatedUser);

        assertThat(result.getName()).isEqualTo("Updated Name");
        assertThat(result.getId()).isEqualTo(savedUser.getId());
    }
}
