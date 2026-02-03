package com.construo.vegetableshop.api.controller;

import com.construo.vegetableshop.api.dto.request.CreateUserRequest;
import com.construo.vegetableshop.api.dto.request.UpdateUserNameRequest;
import com.construo.vegetableshop.api.dto.request.UpdateUserRoleRequest;
import com.construo.vegetableshop.api.dto.response.UserResponse;
import com.construo.vegetableshop.api.mapper.UserApiMapper;
import com.construo.vegetableshop.application.service.UserService;
import com.construo.vegetableshop.domain.exception.EntityNotFoundException;
import com.construo.vegetableshop.domain.model.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;
    private final UserApiMapper userApiMapper;
    private final PasswordEncoder passwordEncoder;

    public UserController(
            final UserService userService,
            final UserApiMapper userApiMapper,
            final PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.userApiMapper = userApiMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@RequestBody final CreateUserRequest request) {
        final String passwordHash = passwordEncoder.encode(request.password());
        final User user = userService.createUser(
                request.email(),
                request.name(),
                passwordHash,
                request.role()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(userApiMapper.toResponse(user));
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        final List<UserResponse> users = userService.findAll().stream()
                .map(userApiMapper::toResponse)
                .toList();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable final Long id) {
        final User user = userService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User", id));
        return ResponseEntity.ok(userApiMapper.toResponse(user));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UserResponse> getUserByEmail(@PathVariable final String email) {
        final User user = userService.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User", email));
        return ResponseEntity.ok(userApiMapper.toResponse(user));
    }

    @PutMapping("/{id}/name")
    public ResponseEntity<UserResponse> updateUserName(
            @PathVariable final Long id,
            @RequestBody final UpdateUserNameRequest request) {
        final User user = userService.updateName(id, request.name());
        return ResponseEntity.ok(userApiMapper.toResponse(user));
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<UserResponse> updateUserRole(
            @PathVariable final Long id,
            @RequestBody final UpdateUserRoleRequest request) {
        final User user = userService.updateRole(id, request.role());
        return ResponseEntity.ok(userApiMapper.toResponse(user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable final Long id) {
        userService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
