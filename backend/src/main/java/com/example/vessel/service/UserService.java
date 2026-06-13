package com.example.vessel.service;
import com.example.vessel.entity.UserEntity;
import com.example.vessel.entity.enums.Role;
import com.example.vessel.repository.UserRepository;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

@Service
@Validated
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

     // Constructor Injection for UserRepository and PasswordEncoder
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<UserEntity> findByEmail(@NotBlank @Email String email) {
        String normalizedEmail = normalizeEmail(email);
        return userRepository.findByEmail(normalizedEmail);  // will automatically create a query to find the email
    }

    public UserEntity createUser(@NotBlank String name, @NotBlank @Email String email, @NotBlank @Size(min = 8) String rawPassword) {
        String normalizedEmail = normalizeEmail(email);
        String normalizedName = normalizeName(name);

        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new IllegalArgumentException("email already exists");
        }
        UserEntity user = new UserEntity();

        user.setName(normalizedName);
        user.setEmail(normalizedEmail);
        user.setRole(Role.USER); // default role
        user.setEncodedPassword(passwordEncoder.encode(rawPassword)); // encode the password before saving

        return userRepository.save(user);

    }

    private static String normalizeName(String name) {
        String normalizedName = name == null ? null : name.trim();
        if (normalizedName == null || normalizedName.isEmpty()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        return normalizedName;
    }

    private static String normalizeEmail(String email) {
        String normalizedEmail = email == null ? null : email.trim().toLowerCase();
        if (normalizedEmail == null || normalizedEmail.isEmpty()) {
            throw new IllegalArgumentException("email must not be blank");
        }
        return normalizedEmail;
    }

}

