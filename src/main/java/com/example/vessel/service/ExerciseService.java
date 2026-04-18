package com.example.vessel.service;
import com.example.vessel.entity.ExerciseEntity;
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

    public List<ExerciseEntity> findAll() {
        return exerciseRepository.findAll();
    }

    // Finds by name case-insensitive
    public Optional<ExerciseEntity> findByName(String name) {
        if (name == null) return Optional.empty();

        String normalized = name.trim();
        if (normalized.isEmpty()) return Optional.empty();

        return exerciseRepository.findByNameIgnoreCase(normalized);
    }



}
