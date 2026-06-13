package com.example.vessel.controller;

import com.example.vessel.controller.dto.request.ExerciseSetCreationRequest;
import com.example.vessel.controller.dto.response.ExerciseSetResponse;
import com.example.vessel.entity.ExerciseSetEntity;
import com.example.vessel.service.ExerciseSetService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import javax.swing.*;
import java.util.List;

/*
    This Controller handles exercise sets created from existing WorkoutSessions
 */
@RestController
@RequestMapping("/api/sessions")
public class ExerciseSetController {

    private final ExerciseSetService exerciseSetService;

    public ExerciseSetController(ExerciseSetService exerciseSetService) {
        this.exerciseSetService = exerciseSetService;
    }

    @GetMapping("/session/{sessionId}")
    public List<ExerciseSetResponse> getAllSessionSets(@PathVariable Long sessionId)
    {
        List<ExerciseSetEntity> exerciseSets = exerciseSetService.getAllExerciseSets(sessionId);
        return exerciseSets.stream().map(ExerciseSetController::toResponse).toList(); // Convert list of entities to list of responses

    }

    @GetMapping("/session/{sessionId}/exercise/{exerciseId}")
    public List<ExerciseSetResponse> getSetsByExercise(@PathVariable Long sessionId, @PathVariable Long exerciseId)
    {
        List<ExerciseSetEntity> exerciseSets = exerciseSetService.getAllExerciseSetsBySessionAndExercise(sessionId, exerciseId);
        return exerciseSets.stream().map(ExerciseSetController::toResponse).toList(); // Convert list of entities to list of responses
    }

    @PostMapping("/session/{sessionId}/sets/createSet")
    public ExerciseSetResponse createExerciseSet(@PathVariable Long sessionId, @Valid @RequestBody ExerciseSetCreationRequest request)
    {
        return toResponse(exerciseSetService
                .createExerciseSet(sessionId, request.getExerciseId(),request.getReps(), request.getWeight(), request.getSetNumber(), request.getWorkoutOrder()));
    }
    private static ExerciseSetResponse toResponse (ExerciseSetEntity exerciseSet) {
        return new ExerciseSetResponse(
                exerciseSet.getId(),
                exerciseSet.getWorkoutSession().getId(),
                exerciseSet.getExercise().getId(),
                exerciseSet.getReps(),
                exerciseSet.getWeight(),
                exerciseSet.getSetNumber(),
                exerciseSet.getWorkoutOrder(),
                exerciseSet.getCreatedAt(),
                exerciseSet.getUpdatedAt()
        );
    }
}
