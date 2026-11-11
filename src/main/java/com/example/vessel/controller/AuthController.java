package com.example.vessel.controller;

import com.example.vessel.controller.dto.request.UserCreationRequest;
import com.example.vessel.controller.dto.request.LoginRequest;
import com.example.vessel.controller.dto.response.AuthResponse;
import com.example.vessel.controller.dto.response.UserResponse;
import com.example.vessel.entity.UserEntity;
import com.example.vessel.service.AuthService;
import com.example.vessel.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return new AuthResponse(authService.login(request));
    }

    @PostMapping("/register")
    public UserResponse createUser(@Valid @RequestBody UserCreationRequest request) {
        UserEntity created = userService.createUser(request.name(), request.email(), request.password());
        return toResponse(created);
    }

    private static UserResponse toResponse(UserEntity user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
