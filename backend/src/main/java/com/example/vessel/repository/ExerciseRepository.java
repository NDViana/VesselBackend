package com.example.vessel.repository;

import com.example.vessel.entity.ExerciseEntity;
import com.example.vessel.entity.enums.MuscleGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ExerciseRepository extends JpaRepository<ExerciseEntity, Long> {

    // Muscle Lookup
    // Optional Avoids null and returns empty
    Optional<ExerciseEntity> findByNameIgnoreCaseAndCreatedByIsNull(String name);
    Optional<ExerciseEntity> findByNameIgnoreCaseAndCreatedBy_Id(String name, Long userId);

    @Query("""
            select e
            from ExerciseEntity e
            where e.createdBy is null or e.createdBy.id = :userId
            order by e.name asc
            """)
    List<ExerciseEntity> findVisibleExercises(@Param("userId") Long userId);

    @Query("""
            select e
            from ExerciseEntity e
            where e.muscleGroup = :muscleGroup
              and (e.createdBy is null or e.createdBy.id = :userId)
            order by e.name asc
            """)
    List<ExerciseEntity> findVisibleExercisesByMuscleGroup(
            @Param("userId") Long userId,
            @Param("muscleGroup") MuscleGroup muscleGroup
    );

    @Query("""
            select e
            from ExerciseEntity e
            where lower(e.name) like lower(concat('%', :query, '%'))
              and (e.createdBy is null or e.createdBy.id = :userId)
            order by e.name asc
            """)
    List<ExerciseEntity> searchVisibleExercises(
            @Param("userId") Long userId,
            @Param("query") String query
    );
}
