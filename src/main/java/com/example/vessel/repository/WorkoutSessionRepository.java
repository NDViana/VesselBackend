package com.example.vessel.repository;
import com.example.vessel.entity.WorkoutSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/*
    These are Query Methods if you want to create a repository method,
    you can just write the method signature and spring will create the query for you.
    Create a new repository if you want to include all workout session methods.
 */
public interface WorkoutSessionRepository extends JpaRepository<WorkoutSessionEntity,Long> {

    // get Sessions in Order
    List<WorkoutSessionEntity> findAllByUser_IdOrderByStartTimeDesc(Long userId);
    Optional<WorkoutSessionEntity> findFirstByUser_IdAndEndTimeIsNullOrderByStartTimeDesc(Long userId);
}

