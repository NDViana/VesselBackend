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

    public List<ExerciseEntity> getAllExercises() {
        return exerciseRepository.findAll();
    }

    // Finds by name case-insensitive
    public Optional<ExerciseEntity> findByName(String name) {
        if (name == null) return Optional.empty();

        String normalized = name.trim();
        if (normalized.isEmpty()) return Optional.empty();

        return exerciseRepository.findByNameIgnoreCase(normalized);
    }

    public List<ExerciseEntity> getAllExercisesByMuscleGroup(MuscleGroup muscleGroup)
    {
        if(muscleGroup == null)
        {
            throw new IllegalArgumentException("invalid muscle group");
        }
        return exerciseRepository.findAllByMuscleGroup(muscleGroup);
    }

    public ExerciseEntity getExercise(String name)
    {
        if(name ==null)
        {
            throw new IllegalArgumentException("name must not be blank");
        }
        String normalized = name.trim();
        if(normalized.isEmpty()) {
            throw new IllegalArgumentException("name must not be blank");
        }

        return exerciseRepository.findByNameIgnoreCase(normalized)
                .orElseThrow(() -> new IllegalArgumentException("exercise not found"));
    }

}
