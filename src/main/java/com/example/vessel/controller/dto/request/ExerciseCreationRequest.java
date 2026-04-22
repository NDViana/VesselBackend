package com.example.vessel.controller.dto.request;
import com.example.vessel.entity.enums.MuscleGroup;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NonNull;

/*
    Request for creating a new exercise, used in the endpoint for exercise creation.
    Contains the necessary information to create a new exercise, such as its name and muscle group.
 */
@Getter
public class ExerciseCreationRequest {
    @JsonProperty("name") @NotBlank
    private final String name;
    @JsonProperty("muscleGroup")
    private final MuscleGroup muscleGroup;

    @JsonCreator
    public ExerciseCreationRequest(
            @JsonProperty("name") String name,
            @JsonProperty("muscleGroup") MuscleGroup muscleGroup
    ) {
        this.name = name;
        this.muscleGroup = muscleGroup;
    }
}
