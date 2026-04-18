package com.example.vessel.repository;

import com.example.vessel.entity.ExerciseSetEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ExerciseSetRepository extends JpaRepository<ExerciseSetEntity,Long> {

    // Familiarize with Spring Data JPA in order to understand these
    List<ExerciseSetEntity> findAllByWorkoutSessionIdOrderByWorkoutOrderAsc(Long workoutSessionId); // Session sets in order
    List<ExerciseSetEntity> findAllByExerciseIdOrderByCreatedAtDesc(Long exerciseId); // Exercise Set History
    Optional<ExerciseSetEntity> findFirstByExerciseIdOrderByCreatedAtDesc(Long exerciseId); // Last Set History

    // returns num of deleted
    long deleteAllByExerciseId(Long exerciseId); // Deletes all exercises
    long deleteAllByWorkoutSessionIdAndExerciseId(Long workoutSessionId, Long exerciseId); //Delete sets from session

}
