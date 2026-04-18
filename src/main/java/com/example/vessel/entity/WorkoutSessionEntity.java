package com.example.vessel.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/*
    WorkoutSession Entity
    Meant to serve as a model for workout sessions
    Contains
    -   Creation date
    -   Updated date
    -   id
    -   userId
    -   duration of workout
    -   exerciseSets
 */
@Getter @Setter
@EntityListeners(AuditingEntityListener.class)
@Entity
@Table(name="workout_sessions")
public class WorkoutSessionEntity {

    @Id
    @Column(nullable = false, updatable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OrderBy("workoutOrder ASC")
    @OneToMany(mappedBy = "workoutSession",cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ExerciseSetEntity> exerciseSets = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="user_id")
    private UserEntity user;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private Instant updatedAt;


    // Duration will be derived from end-start
    @Column(name="start_time")
    private Instant startTime;
    @Column(name="end_time")
    private Instant endTime;



}
