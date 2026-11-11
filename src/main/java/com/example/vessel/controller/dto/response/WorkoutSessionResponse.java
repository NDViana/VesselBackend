package com.example.vessel.controller.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;


/*
    Broad Response for a workout session, used in various endpoints.
    Contains basic information about the workout session, such as its start and end time, and the user it belongs to.
 */
public record WorkoutSessionResponse(@JsonProperty("id") Long id, @JsonProperty("userId") Long userId,
                                     @JsonProperty("startTime") Instant startTime,
                                     @JsonProperty("endTime") Instant endTime,
                                     @JsonProperty("createdAt") Instant createdAt,
                                     @JsonProperty("updatedAt") Instant updatedAt) {
}
