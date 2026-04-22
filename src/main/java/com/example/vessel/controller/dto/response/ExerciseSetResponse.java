package com.example.vessel.controller.dto.response;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.Instant;

/*
    Broad Response for an Exercise Set, used in various endpoints.
     Contains basic information about the exercise set,
     such as the exercise performed, reps, weight, and order in the workout session.
 */
@Getter
public class ExerciseSetResponse {
    @JsonProperty("id")
    private final Long id;

    @JsonProperty("workoutSessionId")
    private final Long workoutSessionId;

    @JsonProperty("exerciseId")
    private final Long exerciseId;

    @JsonProperty("reps")
    private final int reps;

    @JsonProperty("weight")
    private final BigDecimal weight;

    @JsonProperty("setNumber")
    private final int setNumber;

    @JsonProperty("workoutOrder")
    private final int workoutOrder;

    @JsonProperty("createdAt")
    private final Instant createdAt;

    @JsonProperty("updatedAt")
    private final Instant updatedAt;

    @JsonCreator
    public ExerciseSetResponse(
            @JsonProperty("id") Long id,
            @JsonProperty("workoutSessionId") Long workoutSessionId,
            @JsonProperty("exerciseId") Long exerciseId,
            @JsonProperty("reps") int reps,
            @JsonProperty("weight") BigDecimal weight,
            @JsonProperty("setNumber") int setNumber,
            @JsonProperty("workoutOrder") int workoutOrder,
            @JsonProperty("createdAt") Instant createdAt,
            @JsonProperty("updatedAt") Instant updatedAt
    ) {
        this.id = id;
        this.workoutSessionId = workoutSessionId;
        this.exerciseId = exerciseId;
        this.reps = reps;
        this.weight = weight;
        this.setNumber = setNumber;
        this.workoutOrder = workoutOrder;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
