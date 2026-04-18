package com.example.vessel.repository;

import com.example.vessel.entity.ExerciseEntity;
import com.example.vessel.entity.enums.MuscleGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface ExerciseRepository extends JpaRepository<ExerciseEntity, Long> {

    // Muscle Lookup
    // Optional Avoids null and returns empty
    Optional<ExerciseEntity> findByNameIgnoreCase(String name);
    List<ExerciseEntity> findAllByMuscleGroup(MuscleGroup muscleGroup);

}
