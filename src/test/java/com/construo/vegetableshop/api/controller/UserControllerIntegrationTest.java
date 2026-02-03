package com.construo.vegetableshop.api.controller;

import com.construo.vegetableshop.api.ApiTestBase;
import com.construo.vegetableshop.api.dto.request.CreateUserRequest;
import com.construo.vegetableshop.api.dto.request.UpdateUserNameRequest;
import com.construo.vegetableshop.api.dto.request.UpdateUserRoleRequest;
import com.construo.vegetableshop.domain.repository.UserRepository;
import com.construo.vegetableshop.domain.valueobject.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static com.construo.vegetableshop.TestDataFactory.createUser;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerIntegrationTest extends ApiTestBase {

    private static final String BASE_URL = "/api/v1/users";

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldCreateUser() throws Exception {
        final var request = new CreateUserRequest(
                "newuser@example.com",
                "New User",
                "password123",
                UserRole.CUSTOMER
        );

        performPost(BASE_URL, request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.email", is("newuser@example.com")))
                .andExpect(jsonPath("$.name", is("New User")))
                .andExpect(jsonPath("$.role", is("CUSTOMER")))
                .andExpect(jsonPath("$.createdAt", notNullValue()))
                .andExpect(jsonPath("$.updatedAt", notNullValue()));
    }

    @Test
    void shouldReturnValidationErrorWhenCreatingUserWithMissingFields() throws Exception {
        final var request = new CreateUserRequest(null, null, null, null);

        performPost(BASE_URL, request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Validation Error")))
                .andExpect(jsonPath("$.messages", hasSize(4)));
    }

    @Test
    void shouldReturnValidationErrorWhenCreatingUserWithDuplicateEmail() throws Exception {
        final var existingUser = createUser();
        userRepository.save(existingUser);

        final var request = new CreateUserRequest(
                existingUser.getEmail(),
                "Another User",
                "password123",
                UserRole.CUSTOMER
        );

        performPost(BASE_URL, request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messages[0]", containsString("already exists")));
    }

    @Test
    void shouldGetAllUsers() throws Exception {
        userRepository.save(createUser("user1@example.com", "User One"));
        userRepository.save(createUser("user2@example.com", "User Two"));

        performGet(BASE_URL)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void shouldGetUserById() throws Exception {
        final var savedUser = userRepository.save(createUser());

        performGet(BASE_URL + "/" + savedUser.getId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(savedUser.getId().intValue())))
                .andExpect(jsonPath("$.email", is(savedUser.getEmail())))
                .andExpect(jsonPath("$.name", is(savedUser.getName())));
    }

    @Test
    void shouldReturnNotFoundForNonExistentUser() throws Exception {
        performGet(BASE_URL + "/999")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void shouldGetUserByEmail() throws Exception {
        final var savedUser = userRepository.save(createUser());

        performGet(BASE_URL + "/email/" + savedUser.getEmail())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is(savedUser.getEmail())));
    }

    @Test
    void shouldUpdateUserName() throws Exception {
        final var savedUser = userRepository.save(createUser());
        final var request = new UpdateUserNameRequest("Updated Name");

        performPut(BASE_URL + "/" + savedUser.getId() + "/name", request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Updated Name")));
    }

    @Test
    void shouldUpdateUserRole() throws Exception {
        final var savedUser = userRepository.save(createUser());
        final var request = new UpdateUserRoleRequest(UserRole.ADMIN);

        performPut(BASE_URL + "/" + savedUser.getId() + "/role", request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role", is("ADMIN")));
    }

    @Test
    void shouldDeleteUser() throws Exception {
        final var savedUser = userRepository.save(createUser());

        performDelete(BASE_URL + "/" + savedUser.getId())
                .andExpect(status().isNoContent());

        performGet(BASE_URL + "/" + savedUser.getId())
                .andExpect(status().isNotFound());
    }
}
