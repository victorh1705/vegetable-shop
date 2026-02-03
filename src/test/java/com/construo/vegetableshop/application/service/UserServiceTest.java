package com.construo.vegetableshop.application.service;

import com.construo.vegetableshop.application.exception.ValidationException;
import com.construo.vegetableshop.application.validation.UserValidator;
import com.construo.vegetableshop.domain.model.User;
import com.construo.vegetableshop.domain.repository.UserRepository;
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
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserValidator userValidator;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, userValidator);
    }

    @Test
    void shouldCreateUser() {
        final var email = "test@example.com";
        final var name = "Test User";
        final var passwordHash = "hashedPassword";
        final var role = UserRole.CUSTOMER;

        when(userRepository.existsByEmail(email)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            final var user = invocation.getArgument(0, User.class);
            return User.reconstitute(1L, user.getEmail(), user.getName(), user.getPasswordHash(),
                    user.getRole(), user.getCreatedAt(), user.getUpdatedAt());
        });

        final var result = userService.createUser(email, name, passwordHash, role);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo(email);
        assertThat(result.getName()).isEqualTo(name);
        verify(userValidator).validateCreate(email, name, passwordHash, role);
    }

    @Test
    void shouldThrowWhenCreatingUserWithExistingEmail() {
        final var email = "existing@example.com";

        when(userRepository.existsByEmail(email)).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(email, "Name", "hash", UserRole.CUSTOMER))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Email already exists");

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenValidationFails() {
        doThrow(new ValidationException("Email cannot be null or blank"))
                .when(userValidator).validateCreate(null, "Name", "hash", UserRole.CUSTOMER);

        assertThatThrownBy(() -> userService.createUser(null, "Name", "hash", UserRole.CUSTOMER))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Email cannot be null or blank");
    }

    @Test
    void shouldFindUserById() {
        final var user = createTestUser(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        final var result = userService.findById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(1L);
    }

    @Test
    void shouldReturnEmptyWhenUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        final var result = userService.findById(99L);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindUserByEmail() {
        final var email = "test@example.com";
        final var user = createTestUser(1L);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        final var result = userService.findByEmail(email);

        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo(email);
    }

    @Test
    void shouldFindAllUsers() {
        final var users = List.of(createTestUser(1L), createTestUser(2L));
        when(userRepository.findAll()).thenReturn(users);

        final var result = userService.findAll();

        assertThat(result).hasSize(2);
    }

    @Test
    void shouldUpdateUserName() {
        final var user = createTestUser(1L);
        final var newName = "Updated Name";

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final var result = userService.updateName(1L, newName);

        assertThat(result.getName()).isEqualTo(newName);
        verify(userValidator).validateUpdateName(newName);
    }

    @Test
    void shouldThrowWhenUpdatingNameOfNonExistentUser() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateName(99L, "New Name"))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void shouldUpdateUserRole() {
        final var user = createTestUser(1L);
        final var newRole = UserRole.ADMIN;

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final var result = userService.updateRole(1L, newRole);

        assertThat(result.getRole()).isEqualTo(newRole);
        verify(userValidator).validateUpdateRole(newRole);
    }

    @Test
    void shouldDeleteUser() {
        final var user = createTestUser(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.deleteById(1L);

        verify(userRepository).deleteById(1L);
    }

    @Test
    void shouldThrowWhenDeletingNonExistentUser() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.deleteById(99L))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("User not found");

        verify(userRepository, never()).deleteById(any());
    }

    private User createTestUser(final Long id) {
        final var now = LocalDateTime.now();
        return User.reconstitute(id, "test@example.com", "Test User", "hashedPassword", UserRole.CUSTOMER, now, now);
    }
}
