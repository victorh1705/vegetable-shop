package com.construo.vegetableshop.infrastructure.persistence.adapter;

import com.construo.vegetableshop.domain.model.User;
import com.construo.vegetableshop.domain.repository.UserRepository;
import com.construo.vegetableshop.infrastructure.persistence.mapper.UserMapper;
import com.construo.vegetableshop.infrastructure.persistence.repository.JpaUserRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class UserRepositoryAdapter implements UserRepository {

    private final JpaUserRepository jpaUserRepository;
    private final UserMapper userMapper;

    public UserRepositoryAdapter(final JpaUserRepository jpaUserRepository, final UserMapper userMapper) {
        this.jpaUserRepository = jpaUserRepository;
        this.userMapper = userMapper;
    }

    @Override
    public User save(final User user) {
        final var entity = userMapper.toEntity(user);
        final var savedEntity = jpaUserRepository.save(entity);
        return userMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<User> findById(final Long id) {
        return jpaUserRepository.findById(id)
                .map(userMapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(final String email) {
        return jpaUserRepository.findByEmail(email)
                .map(userMapper::toDomain);
    }

    @Override
    public List<User> findAll() {
        return jpaUserRepository.findAll().stream()
                .map(userMapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(final Long id) {
        jpaUserRepository.deleteById(id);
    }

    @Override
    public boolean existsByEmail(final String email) {
        return jpaUserRepository.existsByEmail(email);
    }
}
