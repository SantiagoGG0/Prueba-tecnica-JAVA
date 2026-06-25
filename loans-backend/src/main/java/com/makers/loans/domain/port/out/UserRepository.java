package com.makers.loans.domain.port.out;

import com.makers.loans.domain.model.User;

import java.util.Optional;

public interface UserRepository {

    Optional<User> findByEmail(String email);

    Optional<User> findById(Long id);
}
