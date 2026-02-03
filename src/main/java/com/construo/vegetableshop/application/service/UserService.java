package com.construo.vegetableshop.application.service;

import com.construo.vegetableshop.application.exception.ValidationException;
import com.construo.vegetableshop.application.validation.UserValidator;
import com.construo.vegetableshop.domain.model.User;
import com.construo.vegetableshop.domain.repository.UserRepository;
import com.construo.vegetableshop.domain.valueobject.UserRole;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final UserValidator userValidator;

    public UserService(final UserRepository userRepository, final UserValidator userValidator) {
        this.userRepository = userRepository;
        this.userValidator = userValidator;
    }

    public User createUser(final String email, final String name, final String passwordHash, final UserRole role) {
        userValidator.validateCreate(email, name, passwordHash, role);

        if (userRepository.existsByEmail(email)) {
            throw new ValidationException("Email already exists");
        }

        final var user = User.create(email, name, passwordHash, role);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public Optional<User> findById(final Long id) {
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<User> findByEmail(final String email) {
        return userRepository.findByEmail(email);
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User updateName(final Long id, final String newName) {
        userValidator.validateUpdateName(newName);

        final var user = userRepository.findById(id)
                .orElseThrow(() -> new ValidationException("User not found"));

        final var updatedUser = user.withName(newName);
        return userRepository.save(updatedUser);
    }

    public User updateRole(final Long id, final UserRole newRole) {
        userValidator.validateUpdateRole(newRole);

        final var user = userRepository.findById(id)
                .orElseThrow(() -> new ValidationException("User not found"));

        final var updatedUser = user.withRole(newRole);
        return userRepository.save(updatedUser);
    }

    public void deleteById(final Long id) {
        if (userRepository.findById(id).isEmpty()) {
            throw new ValidationException("User not found");
        }
        userRepository.deleteById(id);
    }
}
