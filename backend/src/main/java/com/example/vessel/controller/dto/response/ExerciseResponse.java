package com.example.vessel.controller.dto.response;

import com.example.vessel.entity.enums.MuscleGroup;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

/*
    Broad response for an exercise, used in various endpoints.
    Contains basic information about the exercise, such as its name and muscle group.
 */
@Getter
public class ExerciseResponse {
    @JsonProperty("id")
    private final Long id;

    @JsonProperty("name")
    private final String name;

    @JsonProperty("muscleGroup")
    private final MuscleGroup muscleGroup;

    @JsonCreator
    public ExerciseResponse(
            @JsonProperty("id") Long id,
            @JsonProperty("name") String name,
            @JsonProperty("muscleGroup") MuscleGroup muscleGroup
    ) {
        this.id = id;
        this.name = name;
        this.muscleGroup = muscleGroup;
    }
}
