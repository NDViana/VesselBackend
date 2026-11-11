package com.example.vessel.service;
import com.example.vessel.entity.ExerciseEntity;
import com.example.vessel.entity.UserEntity;
import com.example.vessel.entity.enums.MuscleGroup;
import com.example.vessel.repository.ExerciseRepository;
import com.example.vessel.repository.UserRepository;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Service
@Validated
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;

    public ExerciseService(ExerciseRepository exerciseRepository, UserRepository userRepository) {
        this.exerciseRepository = exerciseRepository;
        this.userRepository = userRepository;
    }

    public List<ExerciseEntity> getAllExercises(@NotNull @Min(1) Long userId) {
        verifyUserExists(userId);
        return exerciseRepository.findVisibleExercises(userId);
    }

    public ExerciseEntity createExercise(@NotNull @Min(1) Long userId, @NotNull MuscleGroup muscleGroup, @NotBlank String name)
    {
        UserEntity user = requireUser(userId);
        ExerciseEntity exercise = new ExerciseEntity();
        exercise.setCreatedBy(user);
        exercise.setName(normalizeName(name));
        exercise.setMuscleGroup(muscleGroup);
        return exerciseRepository.save(exercise);

    }

    // Finds by name case-insensitive
    public Optional<ExerciseEntity> findByName(@NotBlank String name, @NotNull @Min(1) Long userId) {
        verifyUserExists(userId);
        String normalized = normalizeName(name);

        return exerciseRepository.findByNameIgnoreCaseAndCreatedBy_Id(normalized, userId)
                .or(() -> exerciseRepository.findByNameIgnoreCaseAndCreatedByIsNull(normalized));
    }

    public List<ExerciseEntity> getAllExercisesByMuscleGroup(@NotNull @Min(1) Long userId, @NotNull MuscleGroup muscleGroup)
    {
        verifyUserExists(userId);
        return exerciseRepository.findVisibleExercisesByMuscleGroup(userId, muscleGroup);
    }

    public ExerciseEntity getExercise(@NotBlank String name, @NotNull @Min(1) Long userId)
    {
        return findByName(name, userId)
                .orElseThrow(() -> new IllegalArgumentException("exercise not found"));
    }

    public List<ExerciseEntity> searchExercises(String query, @NotNull @Min(1) Long userId) {
        verifyUserExists(userId);

        if (query == null || query.trim().isEmpty()) {
            return getAllExercises(userId);
        }

        return exerciseRepository.searchVisibleExercises(userId, query.trim());
    }

    private void verifyUserExists(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("user not found");
        }
    }

    private UserEntity requireUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("user not found"));
    }

    private static String normalizeName(String name) {
        String normalized = name == null ? null : name.trim();
        if (normalized == null || normalized.isEmpty()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        return normalized;
    }

}
