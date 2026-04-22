package com.example.vessel.controller;

import com.example.vessel.controller.dto.response.ExerciseResponse;
import com.example.vessel.entity.ExerciseEntity;
import com.example.vessel.entity.enums.MuscleGroup;
import com.example.vessel.service.ExerciseService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
    public List<ExerciseResponse> getExercises() {
        List<ExerciseEntity> exercises = exerciseService.getAllExercises();
        return exercises.stream().map(ExerciseController::toResponse).toList();
    }

    @GetMapping("/by-muscle-group")
    public List<ExerciseResponse> getExercisesByMuscleGroup(@RequestParam MuscleGroup muscleGroup)
    {
        List<ExerciseEntity> exercises = exerciseService.getAllExercisesByMuscleGroup(muscleGroup);
        return exercises.stream().map(ExerciseController::toResponse).toList();
    }

    @GetMapping("/by-name")
    public ExerciseResponse getExercise(@RequestParam String name)
    {
        ExerciseEntity exercise = exerciseService.getExercise(name);
        return toResponse(exercise);
    }

    private static ExerciseResponse toResponse(ExerciseEntity exerciseEntity) {
        return new ExerciseResponse(
                exerciseEntity.getId(),
                exerciseEntity.getName(),
                exerciseEntity.getMuscleGroup()
        );
    }
}
