package com.example.vessel.service;
import com.example.vessel.entity.UserEntity;
import com.example.vessel.entity.WorkoutSessionEntity;
import com.example.vessel.repository.UserRepository;
import com.example.vessel.repository.WorkoutSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Validated
public class WorkoutSessionService {

    private final WorkoutSessionRepository workoutSessionRepository;
    private final UserRepository userRepository;

    public WorkoutSessionService(WorkoutSessionRepository workoutSessionRepository, UserRepository userRepository) {
        this.workoutSessionRepository = workoutSessionRepository;
        this.userRepository = userRepository;
    }

    public List<WorkoutSessionEntity> getWorkoutSessions(@NotNull @Min(1) Long userId) {
        verifyUserExists(userId);
        return workoutSessionRepository.findAllByUser_IdOrderByStartTimeDesc(userId);
    }

    // Finds most recent session including current
    public Optional<WorkoutSessionEntity> findCurrentSession(@NotNull @Min(1) Long userId)
    {
        verifyUserExists(userId);
        return workoutSessionRepository.findFirstByUser_IdAndEndTimeIsNullOrderByStartTimeDesc(userId);
    }

    // Either throws error if session exists or creates new Session
    public WorkoutSessionEntity startSession(@NotNull @Min(1) Long userId) {
        UserEntity user = requireUser(userId);
        if (findCurrentSession(userId).isPresent()) {
            throw new IllegalStateException("Active session already exists");
        }

        WorkoutSessionEntity s = new WorkoutSessionEntity();
        s.setStartTime(Instant.now());
        s.setUser(user);
        return workoutSessionRepository.save(s);
    }


    public WorkoutSessionEntity endSession(@NotNull @Min(1) Long userId){
        verifyUserExists(userId);
        WorkoutSessionEntity currentSession = findCurrentSession(userId).orElseThrow(()-> new IllegalStateException("No active session found"));
        currentSession.setEndTime(Instant.now());
        return workoutSessionRepository.save(currentSession);
        
    }

    private void verifyUserExists(Long userId)
    {
        if (!userRepository.existsById(userId))
        {
            throw new IllegalArgumentException("user not found");
        }
    }

    private UserEntity requireUser(Long userId)
    {
        return userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("user not found"));
    }


}
