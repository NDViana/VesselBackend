package com.example.vessel.controller.dto.response;

import com.example.vessel.entity.enums.Role;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/*
    Broad Response for a user, used in various endpoints.
     Contains basic information about the user, such as their name, email, role, and creation time.
 */
public record UserResponse(@JsonProperty("id") Long id, @JsonProperty("name") String name,
                           @JsonProperty("email") String email, @JsonProperty("role") Role role,
                           @JsonProperty("createdAt") Instant createdAt) {
}
