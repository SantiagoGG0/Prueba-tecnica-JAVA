package com.makers.loans.infrastructure.persistence.adapter;

import com.makers.loans.domain.model.User;
import com.makers.loans.domain.port.out.UserRepository;
import com.makers.loans.infrastructure.persistence.entity.UserEntity;
import com.makers.loans.infrastructure.persistence.repository.UserJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository jpa;

    public UserRepositoryAdapter(UserJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpa.findByEmail(email).map(this::toDomain);
    }

    @Override
    public Optional<User> findById(Long id) {
        return jpa.findById(id).map(this::toDomain);
    }

    private User toDomain(UserEntity e) {
        return new User(e.getId(), e.getEmail(), e.getPassword(), e.getRole());
    }
}
