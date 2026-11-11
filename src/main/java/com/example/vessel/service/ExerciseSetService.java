package com.example.vessel.service;
import com.example.vessel.entity.ExerciseEntity;
import com.example.vessel.entity.ExerciseSetEntity;
import com.example.vessel.entity.WorkoutSessionEntity;
import com.example.vessel.repository.ExerciseRepository;
import com.example.vessel.repository.ExerciseSetRepository;
import com.example.vessel.repository.WorkoutSessionRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Validated
public class ExerciseSetService {

    // parent -> child relationship, so we need both repositories to create sets and validate sessions
    private final ExerciseSetRepository exerciseSetRepository;
    private final WorkoutSessionRepository workoutSessionRepository;
    private final ExerciseRepository exerciseRepository;
    public  ExerciseSetService(ExerciseSetRepository exerciseSetRepository, WorkoutSessionRepository workoutSessionRepository, ExerciseRepository exerciseRepository)
    {
        this.exerciseSetRepository = exerciseSetRepository;
        this.workoutSessionRepository = workoutSessionRepository;
        this.exerciseRepository = exerciseRepository;
    }
    // Session sets in order
    public List<ExerciseSetEntity> getAllExerciseSets(@NotNull @Min(1) Long workoutSessionId)
    {
        requireWorkoutSession(workoutSessionId);
        return exerciseSetRepository.findAllByWorkoutSession_IdOrderByWorkoutOrderAsc(workoutSessionId);

    }

    public ExerciseSetEntity createExerciseSet(@NotNull @Min(1) Long sessionId, @NotNull @Min(1) Long exerciseId, @Min(0) int reps, @NotNull @DecimalMin("0.0") BigDecimal weight, @Min(1) int setNumber, @Min(0) int workoutOrder)
    {
        WorkoutSessionEntity workoutSession = requireWorkoutSession(sessionId);
        ExerciseEntity exercise = requireExercise(exerciseId);
        ExerciseSetEntity exerciseSet = new ExerciseSetEntity();
        exerciseSet.setWorkoutSession(workoutSession);
        exerciseSet.setWorkoutOrder(workoutOrder);
        exerciseSet.setWeight(weight);
        exerciseSet.setReps(reps);
        exerciseSet.setExercise(exercise);
        exerciseSet.setSetNumber(setNumber);
        exerciseSet.setCreatedAt(Instant.now());
        exerciseSet.setUpdatedAt(Instant.now());
        exerciseSetRepository.save(exerciseSet);
        return exerciseSet;
    }

    public List<ExerciseSetEntity> getAllExerciseSetsBySessionAndExercise(@NotNull @Min(1) Long workoutSessionId, @NotNull @Min(1) Long exerciseId)
    {
        requireExercise(exerciseId);
        requireWorkoutSession(workoutSessionId);
        return exerciseSetRepository.findAllByWorkoutSession_IdAndExercise_IdOrderByWorkoutOrderAsc(workoutSessionId,exerciseId);
    }

    // Exercise History
    public List<ExerciseSetEntity> getExerciseSetHistory(@NotNull @Min(1) Long exerciseId)
    {
        requireExercise(exerciseId);
        return exerciseSetRepository.findAllByExercise_IdOrderByCreatedAtDesc(exerciseId);
    }

    // Deletes all exercise sets
    public long deleteAllExerciseSets(@NotNull @Min(1) Long exerciseId)
    {
        requireExercise(exerciseId);
        return exerciseSetRepository.deleteAllByExercise_Id(exerciseId);

    }

    public long deleteSessionSets(@NotNull @Min(1) Long workoutSessionId, @NotNull @Min(1) Long exerciseId)
    {
        requireExercise(exerciseId);
        requireWorkoutSession(workoutSessionId);
        return exerciseSetRepository.deleteAllByWorkoutSession_IdAndExercise_Id(workoutSessionId,exerciseId);
    }

    // Exercise History
    public Optional<ExerciseSetEntity> getLastExerciseSet(@NotNull @Min(1) Long exerciseId)
    {
        requireExercise(exerciseId);
        return exerciseSetRepository.findFirstByExercise_IdOrderByCreatedAtDesc(exerciseId);
    }

    private WorkoutSessionEntity requireWorkoutSession(Long workoutSessionId)
    {
        return workoutSessionRepository.findById(workoutSessionId)
                .orElseThrow(() -> new EntityNotFoundException("workout session not found: " + workoutSessionId));
    }

    private ExerciseEntity requireExercise(Long exerciseId)
    {
        return exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new EntityNotFoundException("exercise not found: " + exerciseId));
    }
}

