package com.makers.loans.infrastructure.config;

import com.makers.loans.infrastructure.persistence.entity.UserEntity;
import com.makers.loans.infrastructure.persistence.repository.UserJpaRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public ApplicationRunner seedUsers(UserJpaRepository userRepo, PasswordEncoder encoder) {
        return args -> {
            if (userRepo.count() == 0) {
                var user = new UserEntity();
                user.setEmail("usuario@test.com");
                user.setPassword(encoder.encode("123"));
                user.setRole("USER");
                userRepo.save(user);

                var admin = new UserEntity();
                admin.setEmail("admin@test.com");
                admin.setPassword(encoder.encode("123"));
                admin.setRole("ADMIN");
                userRepo.save(admin);
            }
        };
    }
}
