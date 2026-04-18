package com.example.vessel.service;
import com.example.vessel.entity.UserEntity;
import com.example.vessel.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<UserEntity> findByEmail(String email) {
        if(email == null) {
            throw new IllegalArgumentException("email must not be blank");
        }
        String normalized = email.trim();
        if(normalized.isEmpty()) {
            return Optional.empty();
        }

        normalized = normalized.toLowerCase();
        return userRepository.findByEmail(normalized);  // will automatically create a query to find the email
    }

    // calls find by email and if it returns empty then it returns false
    boolean existsByEmail(String email) {
        if(email == null) {
            throw new IllegalArgumentException("Please enter a valid email");
        }
        String normalized = email.trim();
        if(normalized.isEmpty()) {
            throw new IllegalArgumentException("Please enter a valid email");
        }

        normalized = normalized.toLowerCase();
        return userRepository.findByEmail(normalized).isPresent();

    }

}

