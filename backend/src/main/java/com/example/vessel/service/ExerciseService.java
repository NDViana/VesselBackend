package com.example.vessel.service;
import com.example.vessel.entity.ExerciseEntity;
import com.example.vessel.entity.enums.MuscleGroup;
import com.example.vessel.repository.ExerciseRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;

    public ExerciseService(ExerciseRepository exerciseRepository) {
        this.exerciseRepository = exerciseRepository;
    }

    public List<ExerciseEntity> getAllExercises(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("invalid userId");
        }
        return exerciseRepository.findVisibleExercises(userId);
    }

    // Finds by name case-insensitive
    public Optional<ExerciseEntity> findByName(String name, Long userId) {
        if (userId == null) return Optional.empty();
        if (name == null) return Optional.empty();

        String normalized = name.trim();
        if (normalized.isEmpty()) return Optional.empty();

        return exerciseRepository.findByNameIgnoreCaseAndCreatedBy_Id(normalized, userId)
                .or(() -> exerciseRepository.findByNameIgnoreCaseAndCreatedByIsNull(normalized));
    }

    public List<ExerciseEntity> getAllExercisesByMuscleGroup(Long userId, MuscleGroup muscleGroup)
    {
        if(userId == null)
        {
            throw new IllegalArgumentException("invalid userId");
        }
        if(muscleGroup == null)
        {
            throw new IllegalArgumentException("invalid muscle group");
        }
        return exerciseRepository.findVisibleExercisesByMuscleGroup(userId, muscleGroup);
    }

    public ExerciseEntity getExercise(String name, Long userId)
    {
        if(userId == null)
        {
            throw new IllegalArgumentException("invalid userId");
        }
        if(name ==null)
        {
            throw new IllegalArgumentException("name must not be blank");
        }
        String normalized = name.trim();
        if(normalized.isEmpty()) {
            throw new IllegalArgumentException("name must not be blank");
        }

        return findByName(normalized, userId)
                .orElseThrow(() -> new IllegalArgumentException("exercise not found"));
    }

    public List<ExerciseEntity> searchExercises(String query, Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("invalid userId");
        }

        if (query == null || query.trim().isEmpty()) {
            return getAllExercises(userId);
        }

        return exerciseRepository.searchVisibleExercises(userId, query.trim());
    }

}
