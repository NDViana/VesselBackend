package com.example.vessel.controller.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.Instant;

/*
    Broad Response for an Exercise Set, used in various endpoints.
     Contains basic information about the exercise set,
     such as the exercise performed, reps, weight, and order in the workout session.
 */
public record ExerciseSetResponse(@JsonProperty("id") Long id, @JsonProperty("workoutSessionId") Long workoutSessionId,
                                  @JsonProperty("exerciseId") Long exerciseId, @JsonProperty("reps") int reps,
                                  @JsonProperty("weight") BigDecimal weight, @JsonProperty("setNumber") int setNumber,
                                  @JsonProperty("workoutOrder") int workoutOrder,
                                  @JsonProperty("createdAt") Instant createdAt,
                                  @JsonProperty("updatedAt") Instant updatedAt) {
}
