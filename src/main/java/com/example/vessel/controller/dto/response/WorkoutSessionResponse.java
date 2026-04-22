package com.example.vessel.controller.dto.response;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import java.time.Instant;


/*
    Broad Response for a workout session, used in various endpoints.
    Contains basic information about the workout session, such as its start and end time, and the user it belongs to.
 */
@Getter
public class WorkoutSessionResponse {
    @JsonProperty("id")
    private final Long id;

    @JsonProperty("userId")
    private final Long userId;

    @JsonProperty("startTime")
    private final Instant startTime;

    @JsonProperty("endTime")
    private final Instant endTime;

    @JsonProperty("createdAt")
    private final Instant createdAt;

    @JsonProperty("updatedAt")
    private final Instant updatedAt;

    @JsonCreator
    public WorkoutSessionResponse(
            @JsonProperty("id") Long id,
            @JsonProperty("userId") Long userId,
            @JsonProperty("startTime") Instant startTime,
            @JsonProperty("endTime") Instant endTime,
            @JsonProperty("createdAt") Instant createdAt,
            @JsonProperty("updatedAt") Instant updatedAt
    ) {
        this.id = id;
        this.userId = userId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
