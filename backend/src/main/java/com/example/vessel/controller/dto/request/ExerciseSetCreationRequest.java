package com.example.vessel.controller.dto.request;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/*
    Request for creating an exercise set, used in the endpoint for adding a new set to a workout session.
    Contains the necessary information to create an exercise set,
    such as the workout session ID, exercise ID, number of reps, weight, set number, and workout order.
 */
public record ExerciseSetCreationRequest(@JsonProperty("exerciseId") @NotNull @Positive Long exerciseId,
                                         @JsonProperty("reps") @Min(0) Integer reps,
                                         @JsonProperty("weight") @DecimalMin("0.0") BigDecimal weight,
                                         @JsonProperty("setNumber") @Min(1) int setNumber,
                                         @JsonProperty("workoutOrder") @Min(0) int workoutOrder) {
    @JsonCreator
    public ExerciseSetCreationRequest(
            @JsonProperty("exerciseId") Long exerciseId,
            @JsonProperty("reps") @Nullable Integer reps,
            @JsonProperty("weight") @Nullable BigDecimal weight,
            @JsonProperty("setNumber") int setNumber,
            @JsonProperty("workoutOrder") int workoutOrder
    ) {
        this.exerciseId = exerciseId;
        this.reps = reps;
        this.weight = weight;
        this.setNumber = setNumber;
        this.workoutOrder = workoutOrder;
    }
}
