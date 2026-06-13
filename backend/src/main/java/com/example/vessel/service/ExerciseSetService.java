package com.example.vessel.service;
import com.example.vessel.entity.ExerciseEntity;
import com.example.vessel.entity.ExerciseSetEntity;
import com.example.vessel.entity.WorkoutSessionEntity;
import com.example.vessel.repository.ExerciseRepository;
import com.example.vessel.repository.ExerciseSetRepository;
import com.example.vessel.repository.WorkoutSessionRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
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
    public List<ExerciseSetEntity> getAllExerciseSets(Long workoutSessionId)
    {
        if(workoutSessionId == null)
        {
            throw new IllegalArgumentException("invalid workoutSessionId");
        }
        return exerciseSetRepository.findAllByWorkoutSession_IdOrderByWorkoutOrderAsc(workoutSessionId);

    }

    public ExerciseSetEntity createExerciseSet(Long sessionId, Long exerciseId, int reps, BigDecimal weight, int setNumber, int workoutOrder)
    {
        if(sessionId == null)
        {
            throw new IllegalArgumentException("invalid set");
        }
        if(exerciseId == null)
        {
            throw new IllegalArgumentException("invalid exercise");
        }
        if(reps < 0)
        {
            throw new IllegalArgumentException("reps must be non-negative");
        }
        if(weight.compareTo(BigDecimal.ZERO) < 0)
        {
            throw new IllegalArgumentException("weight must be non-negative");
        }
        WorkoutSessionEntity workoutSession = workoutSessionRepository.findById(sessionId)
                .orElseThrow(()-> new EntityNotFoundException("Session ID Not found: "+ sessionId));
        ExerciseEntity exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(()-> new EntityNotFoundException("Exercise ID Not found: "+ exerciseId));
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

    public List<ExerciseSetEntity> getAllExerciseSetsBySessionAndExercise(Long workoutSessionId, Long exerciseId)
    {
        if(workoutSessionId == null)
        {
            throw new IllegalArgumentException("invalid workoutSessionId");
        }
        if(exerciseId == null)
        {
            throw new IllegalArgumentException("invalid exerciseId");
        }
        return exerciseSetRepository.findAllByWorkoutSession_IdAndExercise_IdOrderByWorkoutOrderAsc(workoutSessionId,exerciseId);
    }

    // Exercise History
    public List<ExerciseSetEntity> getExerciseSetHistory(Long exerciseId)
    {
        if(exerciseId == null)
        {
            throw new IllegalArgumentException("invalid exerciseId");
        }
        return exerciseSetRepository.findAllByExercise_IdOrderByCreatedAtDesc(exerciseId);
    }

    // Deletes all exercise sets
    public long deleteAllExerciseSets(Long exerciseId)
    {
        if(exerciseId == null)
        {
            throw new IllegalArgumentException("invalid exerciseId");
        }
        return exerciseSetRepository.deleteAllByExercise_Id(exerciseId);

    }

    public long deleteSessionSets(Long workoutSessionId, Long exerciseId)
    {
        if(exerciseId == null)
        {
            throw new IllegalArgumentException("invalid exerciseId");
        }
        if(workoutSessionId == null)
        {
            throw new IllegalArgumentException("invalid workoutSessionId");
        }
        return exerciseSetRepository.deleteAllByWorkoutSession_IdAndExercise_Id(workoutSessionId,exerciseId);
    }

    // Exercise History
    public Optional<ExerciseSetEntity> getLastExerciseSet(Long exerciseId)
    {
        if(exerciseId == null)
        {
            throw new IllegalArgumentException("invalid exerciseId");
        }
        return exerciseSetRepository.findFirstByExercise_IdOrderByCreatedAtDesc(exerciseId);
    }
}

