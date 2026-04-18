package com.example.vessel.repository;
import com.example.vessel.entity.WorkoutSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkoutSessionRepository extends JpaRepository<WorkoutSessionEntity,Long> {

    // get Sessions in Order
    List<WorkoutSessionEntity> findAllByUserIdOrderByStartTimeDesc(Long userId);

    Optional<WorkoutSessionEntity> findFirstByUserIdAndEndTimeIsNullOrderByStartTimeDesc(Long userId);

}

