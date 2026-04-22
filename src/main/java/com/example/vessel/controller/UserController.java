package com.example.vessel.controller;
import com.example.vessel.controller.dto.request.UserCreationRequest;
import com.example.vessel.controller.dto.response.UserResponse;
import com.example.vessel.entity.UserEntity;
import com.example.vessel.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/*
    UserController is responsible for handling HTTP requests related to user operations, such as retrieving user information and creating new users.
    It interacts with the UserService to perform business logic operations and returns appropriate responses to the client.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /*
        Returns user information by email
    */
    @GetMapping("/by-email")
    public UserResponse getUserByEmail(@RequestParam String email) {
        UserEntity user = userService.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User with email " + email + " not found"));
        return toResponse(user);
    }

    @PostMapping
    public UserResponse createUser(@Valid @RequestBody UserCreationRequest request) {
        UserEntity created = userService.createUser(request.getName(), request.getEmail(), request.getPassword());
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
