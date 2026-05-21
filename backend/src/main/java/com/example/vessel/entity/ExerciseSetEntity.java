package com.example.vessel.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;


@Entity
@Table(
        name="exercise_sets",
        uniqueConstraints = {
                @UniqueConstraint(
                        name="set_session_workout_order",
                        columnNames = {"workout_session_id","workout_order"}
                )
        }
)
/*
    Exercise Sets Entity
    Meant to serve as a model for Exercise Sets
    Contains
    -   id
    -   workoutSessions
    -   weight
    -   reps
    -   exercise
    -   setNumber
    -   creation Date
    -   updated Date
    -   workout Order
 */
@Getter @Setter
@EntityListeners(AuditingEntityListener.class)
public class ExerciseSetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false, updatable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false,name = "workout_session_id")
    private WorkoutSessionEntity workoutSession;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "exercise_id")
    private ExerciseEntity exercise;

    @Setter
    @Column(nullable = false)
    private int reps;

    @Setter
    @Column(nullable = false)
    private BigDecimal weight;


    @Column(nullable = false)
    private int setNumber;

    @Column(name = "workout_order", nullable = false)
    private int workoutOrder;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private Instant updatedAt;


}
