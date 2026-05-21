package com.example.vessel.service;
import com.example.vessel.entity.UserEntity;
import com.example.vessel.entity.enums.Role;
import com.example.vessel.repository.UserRepository;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

     // Constructor Injection for UserRepository and PasswordEncoder
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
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

    public boolean existsByEmail(String email)
    {
        if(email == null) {
            throw new IllegalArgumentException("email must not be blank");
        }
        String normalized = email.trim();
        if(normalized.isEmpty()) {
            return false;
        }
        normalized = normalized.toLowerCase();
        return userRepository.existsByEmail(normalized);
    }

    public UserEntity createUser(String name, String email, String rawPassword) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("name must not be blank");
        if (email == null || email.trim().isEmpty()) throw new IllegalArgumentException("email must not be blank");
        if (rawPassword == null || rawPassword.isBlank()) throw new IllegalArgumentException("password must not be blank");
        if (rawPassword.length() < 8) throw new IllegalArgumentException("password must be at least 8 characters long");
        String normalizedEmail = email.trim().toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("email already exists");
        }
        UserEntity user = new UserEntity();

        user.setName(name.trim());
        user.setEmail(normalizedEmail);
        user.setRole(Role.USER); // default role
        user.setEncodedPassword(passwordEncoder.encode(rawPassword)); // encode the password before saving

        return userRepository.save(user);

    }

}

