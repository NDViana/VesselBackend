package com.example.vessel.service;
import com.example.vessel.entity.ExerciseEntity;
import com.example.vessel.entity.UserEntity;
import com.example.vessel.entity.enums.MuscleGroup;
import com.example.vessel.repository.ExerciseRepository;
import com.example.vessel.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;

@Service
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;

    public ExerciseService(ExerciseRepository exerciseRepository, UserRepository userRepository) {
        this.exerciseRepository = exerciseRepository;
        this.userRepository = userRepository;
    }

    public List<ExerciseEntity> getAllExercises(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("invalid userId");
        }
        return exerciseRepository.findVisibleExercises(userId);
    }

    public ExerciseEntity createExercise(Long userId, MuscleGroup muscleGroup, String name)
    {
        if (userId == null)
        {
            throw new IllegalArgumentException("invalid userId");
        }
        if(muscleGroup == null)
        {
            throw new IllegalArgumentException("invalid muscle group");
        }
        if (name == null || name.trim().isEmpty())
        {
            throw new IllegalArgumentException("name must not be blank");
        }
        ExerciseEntity exercise = new ExerciseEntity();
        Optional<UserEntity> user = userRepository.findById(userId);
        user.ifPresent(exercise::setCreatedBy);
        exercise.setName(name);
        exercise.setMuscleGroup(muscleGroup);
        return exerciseRepository.save(exercise);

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
