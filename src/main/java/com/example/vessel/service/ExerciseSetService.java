package com.example.vessel.service;
import com.example.vessel.entity.ExerciseSetEntity;
import com.example.vessel.repository.ExerciseSetRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ExerciseSetService {

    private final ExerciseSetRepository exerciseSetRepository;

    public  ExerciseSetService(ExerciseSetRepository exerciseSetRepository) {
        this.exerciseSetRepository = exerciseSetRepository;
    }

    // Session sets in order
    public List<ExerciseSetEntity> getOrderedSessionSets(Long workoutSessionId)
    {
        if(workoutSessionId == null)
        {
            throw new IllegalArgumentException("invalid workoutSessionId");
        }
        return exerciseSetRepository.findAllByWorkoutSessionIdOrderByWorkoutOrderAsc(workoutSessionId);

    }

    // Exercise History
    public List<ExerciseSetEntity> getExerciseSetHistory(Long exerciseId)
    {
        if(exerciseId == null)
        {
            throw new IllegalArgumentException("invalid exerciseId");
        }
        return exerciseSetRepository.findAllByExerciseIdOrderByCreatedAtDesc(exerciseId);
    }

    // Deletes all exercise sets
    public long deleteAllExerciseSets(Long exerciseId)
    {
        if(exerciseId == null)
        {
            throw new IllegalArgumentException("invalid exerciseId");
        }
        return exerciseSetRepository.deleteAllByExerciseId(exerciseId);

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
        return exerciseSetRepository.deleteAllByWorkoutSessionIdAndExerciseId(workoutSessionId,exerciseId);
    }

    // Exercise History
    public Optional<ExerciseSetEntity> getLastExerciseSet(Long exerciseId)
    {
        if(exerciseId == null)
        {
            throw new IllegalArgumentException("invalid exerciseId");
        }
        return exerciseSetRepository.findFirstByExerciseIdOrderByCreatedAtDesc(exerciseId);
    }
}

