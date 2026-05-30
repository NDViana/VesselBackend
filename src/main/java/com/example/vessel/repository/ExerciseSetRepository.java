package com.example.vessel.repository;

import com.example.vessel.entity.ExerciseSetEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ExerciseSetRepository extends JpaRepository<ExerciseSetEntity,Long> {

    // Familiarize with Spring Data JPA in order to understand these
    List<ExerciseSetEntity> findAllByWorkoutSession_IdAndExercise_IdOrderByWorkoutOrderAsc(Long workoutSessionId, Long exerciseId); // Session Exercise Set History
    List<ExerciseSetEntity> findAllByWorkoutSession_IdOrderByWorkoutOrderAsc(Long workoutSessionId); // Session sets in order
    List<ExerciseSetEntity> findAllByExercise_IdOrderByCreatedAtDesc(Long exerciseId); // Exercise Set History
    Optional<ExerciseSetEntity> findFirstByExercise_IdOrderByCreatedAtDesc(Long exerciseId); // Last Set History


    // returns num of deleted
    long deleteAllByExercise_Id(Long exerciseId); // Deletes all exercises
    long deleteAllByWorkoutSession_IdAndExercise_Id(Long workoutSessionId, Long exerciseId); //Delete sets from session

}
