package com.example.vessel.controller.dto.response;

import com.example.vessel.entity.enums.Role;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.time.Instant;

/*
    Broad Response for a user, used in various endpoints.
     Contains basic information about the user, such as their name, email, role, and creation time.
 */
@Getter
public class UserResponse {
    @JsonProperty("id")
    private final Long id;

    @JsonProperty("name")
    private final String name;

    @JsonProperty("email")
    private final String email;

    @JsonProperty("role")
    private final Role role;

    @JsonProperty("createdAt")
    private final Instant createdAt;

    @JsonCreator
    public UserResponse(
            @JsonProperty("id") Long id,
            @JsonProperty("name") String name,
            @JsonProperty("email") String email,
            @JsonProperty("role") Role role,
            @JsonProperty("createdAt") Instant createdAt
    ) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.createdAt = createdAt;
    }
}
