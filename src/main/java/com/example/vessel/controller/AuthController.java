package com.example.vessel.controller;

import com.example.vessel.controller.dto.request.LoginRequest;
import com.example.vessel.controller.dto.request.UserCreationRequest;
import com.example.vessel.controller.dto.response.AuthResponse;
import com.example.vessel.controller.dto.response.UserResponse;
import com.example.vessel.entity.UserEntity;
import com.example.vessel.service.AuthService;
import com.example.vessel.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller mapping for authentication endpoints.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    // login endpoint
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return new AuthResponse(authService.login(request));
    }

    // registration endpoint
    @PostMapping("/register")
    public UserResponse createUser(@Valid @RequestBody UserCreationRequest request) {
        UserEntity created = userService.createUser(request.name(), request.email(), request.password());
        return toResponse(created);
    }

    // convert UserEntity to UserResponse DTO
    private static UserResponse toResponse(UserEntity user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt());
    }
}