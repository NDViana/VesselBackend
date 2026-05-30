package com.example.vessel.controller;

import com.example.vessel.controller.dto.response.ExerciseSetResponse;
import com.example.vessel.controller.dto.response.WorkoutSessionResponse;
import com.example.vessel.entity.WorkoutSessionEntity;
import com.example.vessel.service.WorkoutSessionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
    WorkoutSessionController is responsible for handling HTTP requests related to workout sessions.
    It provides endpoints to start, stop, and retrieve workout sessions for a specific user.
 */
@RestController
@RequestMapping("/api/users/{userId}/workout-sessions")
public class WorkoutSessionController {
    private final WorkoutSessionService workoutSessionService;

    public WorkoutSessionController(WorkoutSessionService workoutSessionService) {
        this.workoutSessionService = workoutSessionService;
    }


    // Creates a new workout session taking in the userId from the path
    @PostMapping("/start")
    public WorkoutSessionResponse startWorkoutSession(@PathVariable Long userId)
    {
        WorkoutSessionEntity workoutSession = workoutSessionService.startSession(userId);
        return new WorkoutSessionResponse(
               workoutSession.getId(),
               workoutSession.getUser().getId(),
               workoutSession.getStartTime(),
               workoutSession.getEndTime(),
               workoutSession.getCreatedAt(),
               workoutSession.getUpdatedAt()
       );
    }
    @PostMapping("/stop")
    public WorkoutSessionResponse stopWorkoutSession(@PathVariable Long userId)
    {
        WorkoutSessionEntity workoutSession = workoutSessionService.endSession(userId);
        return toResponse(workoutSession);
    }

    @GetMapping()
    public List<WorkoutSessionResponse> getWorkoutSessions(@PathVariable Long userId)
    {
        List<WorkoutSessionEntity> workoutSessions = workoutSessionService.getWorkoutSessions(userId);
        return workoutSessions.stream().map(WorkoutSessionController::toResponse).toList();
    }

    private static WorkoutSessionResponse toResponse(WorkoutSessionEntity workoutSession) {
        return new WorkoutSessionResponse(
                workoutSession.getId(),
                workoutSession.getUser().getId(),
                workoutSession.getStartTime(),
                workoutSession.getEndTime(),
                workoutSession.getCreatedAt(),
                workoutSession.getUpdatedAt()
        );
    }


}
