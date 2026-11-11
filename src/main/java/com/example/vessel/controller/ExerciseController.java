package com.example.vessel.controller;

import com.example.vessel.controller.dto.request.ExerciseCreationRequest;
import com.example.vessel.controller.dto.response.ExerciseResponse;
import com.example.vessel.entity.ExerciseEntity;
import com.example.vessel.entity.enums.MuscleGroup;
import com.example.vessel.service.ExerciseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
    ExerciseController is responsible for handling HTTP requests related to exercises.
    It provides endpoints to retrieve exercise information and interacts with the ExerciseService
    to perform business logic operations.
 */
@RestController
@RequestMapping("/api/exercises")
public class ExerciseController {

    private final ExerciseService exerciseService;


    public ExerciseController(ExerciseService exerciseService) {
        this.exerciseService = exerciseService;
    }


    @GetMapping("/all")
    public List<ExerciseResponse> getExercises(@RequestParam Long userId) {
        List<ExerciseEntity> exercises = exerciseService.getAllExercises(userId);
        return exercises.stream().map(ExerciseController::toResponse).toList();
    }

    @PostMapping("/create")
    public ExerciseResponse createExercise(
            @RequestParam Long userId,
            @Valid @RequestBody ExerciseCreationRequest exerciseCreationRequest
    )
    {
        ExerciseEntity exercise = exerciseService.createExercise(userId, exerciseCreationRequest.muscleGroup(), exerciseCreationRequest.name());
        return toResponse(exercise);
    }

    @GetMapping("/by-muscle-group")
    public List<ExerciseResponse> getExercisesByMuscleGroup(
            @RequestParam Long userId,
            @RequestParam MuscleGroup muscleGroup
    )
    {
        List<ExerciseEntity> exercises = exerciseService.getAllExercisesByMuscleGroup(userId, muscleGroup);
        return exercises.stream().map(ExerciseController::toResponse).toList();
    }

    @GetMapping("/by-name")
    public ExerciseResponse getExercise(
            @RequestParam Long userId,
            @RequestParam String name
    )
    {
        ExerciseEntity exercise = exerciseService.getExercise(name, userId);
        return toResponse(exercise);
    }

    @GetMapping("/search")
    public List<ExerciseResponse> searchExercises(
            @RequestParam Long userId,
            @RequestParam String query
    ) {
        List<ExerciseEntity> exercises = exerciseService.searchExercises(query, userId);
        return exercises.stream().map(ExerciseController::toResponse).toList();
    }

    private static ExerciseResponse toResponse(ExerciseEntity exerciseEntity) {
        return new ExerciseResponse(
                exerciseEntity.getId(),
                exerciseEntity.getName(),
                exerciseEntity.getMuscleGroup()
        );
    }
}
