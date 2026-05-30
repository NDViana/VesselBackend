package com.example.vessel.service;
import com.example.vessel.entity.UserEntity;
import com.example.vessel.entity.WorkoutSessionEntity;
import com.example.vessel.repository.UserRepository;
import com.example.vessel.repository.WorkoutSessionRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class WorkoutSessionService {

    private final WorkoutSessionRepository workoutSessionRepository;
    private final UserRepository userRepository;

    public WorkoutSessionService(WorkoutSessionRepository workoutSessionRepository, UserRepository userRepository) {
        this.workoutSessionRepository = workoutSessionRepository;
        this.userRepository = userRepository;
    }

    public List<WorkoutSessionEntity> getWorkoutSessions(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("invalid userId");
        }
        return workoutSessionRepository.findAllByUser_IdOrderByStartTimeDesc(userId);
    }

    // Finds most recent session including current
    public Optional<WorkoutSessionEntity> findCurrentSession(Long userId)
    {
        if (userId == null) {
            throw new IllegalArgumentException("invalid userId");
        }
        return workoutSessionRepository.findFirstByUser_IdAndEndTimeIsNullOrderByStartTimeDesc(userId);
    }

    // Either throws error if session exists or creates new Session
    public WorkoutSessionEntity startSession(Long userId) {
        if (userId == null) throw new IllegalArgumentException("invalid userId");

        if (findCurrentSession(userId).isPresent()) {
            throw new IllegalStateException("Active session already exists");
        }

        WorkoutSessionEntity s = new WorkoutSessionEntity();
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("invalid user id"));
        s.setStartTime(Instant.now());
        s.setUser(user);
        return workoutSessionRepository.save(s);
    }


    public WorkoutSessionEntity endSession(Long userId){
        if (userId == null) throw new IllegalArgumentException("invalid userId");

        WorkoutSessionEntity currentSession = findCurrentSession(userId).orElseThrow(()-> new IllegalStateException("No active session found"));
        currentSession.setEndTime(Instant.now());
        return workoutSessionRepository.save(currentSession);
        
    }


}
