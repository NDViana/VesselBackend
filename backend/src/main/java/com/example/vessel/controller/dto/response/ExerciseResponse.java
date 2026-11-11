package com.example.vessel.controller.dto.response;

import com.example.vessel.entity.enums.MuscleGroup;
import com.fasterxml.jackson.annotation.JsonProperty;

/*
    Broad response for an exercise, used in various endpoints.
    Contains basic information about the exercise, such as its name and muscle group.
 */
public record ExerciseResponse(@JsonProperty("id") Long id, @JsonProperty("name") String name,
                               @JsonProperty("muscleGroup") MuscleGroup muscleGroup) {
}
