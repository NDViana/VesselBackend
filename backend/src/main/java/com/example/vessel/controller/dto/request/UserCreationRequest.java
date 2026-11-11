package com.example.vessel.controller.dto.request;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/*
    Request for creating a new user, used in the endpoint for user registration.
    Contains the necessary information to create a new user, such as their name, email, and password.
 */
public record UserCreationRequest(@JsonProperty("name") @NotBlank String name,
                                  @JsonProperty("email") @NotBlank @Email String email,
                                  @JsonProperty("password") @NotBlank @Size(min = 8) String password) {
    @JsonCreator
    public UserCreationRequest(
            @JsonProperty("name") String name,
            @JsonProperty("email") String email,
            @JsonProperty("password") String password
    ) {
        this.name = name;
        this.email = email;
        this.password = password;
    }
}
