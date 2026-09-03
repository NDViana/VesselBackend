package com.example.vessel.service;

import com.example.vessel.entity.ExerciseEntity;
import com.example.vessel.entity.ExerciseSetEntity;
import com.example.vessel.entity.UserEntity;
import com.example.vessel.entity.WorkoutSessionEntity;
import com.example.vessel.entity.enums.MuscleGroup;
import com.example.vessel.entity.enums.Role;
import com.example.vessel.repository.ExerciseRepository;
import com.example.vessel.repository.ExerciseSetRepository;
import com.example.vessel.repository.WorkoutSessionRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExerciseSetServiceTest {

    private static final Long SESSION_ID = 1L;
    private static final Long EXERCISE_ID = 2L;

    @Mock
    private ExerciseSetRepository exerciseSetRepository;

    @Mock
    private WorkoutSessionRepository workoutSessionRepository;

    @Mock
    private ExerciseRepository exerciseRepository;

    @InjectMocks
    private ExerciseSetService exerciseSetService;

    @Test
    void getAllExerciseSets_returnsOrderedSetsForExistingSession() {
        List<ExerciseSetEntity> sets = List.of(exerciseSet());
        when(workoutSessionRepository.findById(SESSION_ID)).thenReturn(Optional.of(workoutSession()));
        when(exerciseSetRepository.findAllByWorkoutSession_IdOrderByWorkoutOrderAsc(SESSION_ID)).thenReturn(sets);

        List<ExerciseSetEntity> result = exerciseSetService.getAllExerciseSets(SESSION_ID);

        assertThat(result).isEqualTo(sets);
        verify(workoutSessionRepository).findById(SESSION_ID);
        verify(exerciseSetRepository).findAllByWorkoutSession_IdOrderByWorkoutOrderAsc(SESSION_ID);
        verifyNoMoreInteractions(exerciseSetRepository, workoutSessionRepository, exerciseRepository);
    }

    @Test
    void createExerciseSet_savesNewSet() {
        WorkoutSessionEntity session = workoutSession();
        ExerciseEntity exercise = exercise();
        when(workoutSessionRepository.findById(SESSION_ID)).thenReturn(Optional.of(session));
        when(exerciseRepository.findById(EXERCISE_ID)).thenReturn(Optional.of(exercise));
        when(exerciseSetRepository.save(any(ExerciseSetEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ExerciseSetEntity result = exerciseSetService.createExerciseSet(
                SESSION_ID, EXERCISE_ID, 12, BigDecimal.valueOf(80), 3, 7);

        ArgumentCaptor<ExerciseSetEntity> captor = ArgumentCaptor.forClass(ExerciseSetEntity.class);
        verify(exerciseSetRepository).save(captor.capture());
        ExerciseSetEntity saved = captor.getValue();

        assertThat(saved.getWorkoutSession()).isSameAs(session);
        assertThat(saved.getExercise()).isSameAs(exercise);
        assertThat(saved.getReps()).isEqualTo(12);
        assertThat(saved.getWeight()).isEqualByComparingTo("80");
        assertThat(saved.getSetNumber()).isEqualTo(3);
        assertThat(saved.getWorkoutOrder()).isEqualTo(7);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
        assertThat(result).isSameAs(saved);
        verify(workoutSessionRepository).findById(SESSION_ID);
        verify(exerciseRepository).findById(EXERCISE_ID);
        verifyNoMoreInteractions(exerciseSetRepository, workoutSessionRepository, exerciseRepository);
    }

    @Test
    void createExerciseSet_throwsWhenSessionIsMissing() {
        when(workoutSessionRepository.findById(SESSION_ID)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> exerciseSetService.createExerciseSet(SESSION_ID, EXERCISE_ID, 12, BigDecimal.valueOf(80), 3, 7));

        assertThat(exception).hasMessage("workout session not found: 1");
        verify(workoutSessionRepository).findById(SESSION_ID);
        verifyNoInteractions(exerciseRepository, exerciseSetRepository);
    }

    @Test
    void getAllExerciseSetsBySessionAndExercise_returnsMatchingSets() {
        List<ExerciseSetEntity> sets = List.of(exerciseSet());
        when(exerciseRepository.findById(EXERCISE_ID)).thenReturn(Optional.of(exercise()));
        when(workoutSessionRepository.findById(SESSION_ID)).thenReturn(Optional.of(workoutSession()));
        when(exerciseSetRepository.findAllByWorkoutSession_IdAndExercise_IdOrderByWorkoutOrderAsc(SESSION_ID, EXERCISE_ID))
                .thenReturn(sets);

        List<ExerciseSetEntity> result = exerciseSetService.getAllExerciseSetsBySessionAndExercise(SESSION_ID, EXERCISE_ID);

        assertThat(result).isEqualTo(sets);
        verify(exerciseRepository).findById(EXERCISE_ID);
        verify(workoutSessionRepository).findById(SESSION_ID);
        verify(exerciseSetRepository).findAllByWorkoutSession_IdAndExercise_IdOrderByWorkoutOrderAsc(SESSION_ID, EXERCISE_ID);
        verifyNoMoreInteractions(exerciseSetRepository, workoutSessionRepository, exerciseRepository);
    }

    @Test
    void getExerciseSetHistory_returnsExerciseHistory() {
        List<ExerciseSetEntity> history = List.of(exerciseSet());
        when(exerciseRepository.findById(EXERCISE_ID)).thenReturn(Optional.of(exercise()));
        when(exerciseSetRepository.findAllByExercise_IdOrderByCreatedAtDesc(EXERCISE_ID)).thenReturn(history);

        List<ExerciseSetEntity> result = exerciseSetService.getExerciseSetHistory(EXERCISE_ID);

        assertThat(result).isEqualTo(history);
        verify(exerciseRepository).findById(EXERCISE_ID);
        verify(exerciseSetRepository).findAllByExercise_IdOrderByCreatedAtDesc(EXERCISE_ID);
        verifyNoMoreInteractions(exerciseSetRepository, workoutSessionRepository, exerciseRepository);
    }

    @Test
    void getLastExerciseSet_returnsMostRecentExerciseSet() {
        ExerciseSetEntity last = exerciseSet();
        when(exerciseRepository.findById(EXERCISE_ID)).thenReturn(Optional.of(exercise()));
        when(exerciseSetRepository.findFirstByExercise_IdOrderByCreatedAtDesc(EXERCISE_ID)).thenReturn(Optional.of(last));

        Optional<ExerciseSetEntity> result = exerciseSetService.getLastExerciseSet(EXERCISE_ID);

        assertThat(result).containsSame(last);
        verify(exerciseRepository).findById(EXERCISE_ID);
        verify(exerciseSetRepository).findFirstByExercise_IdOrderByCreatedAtDesc(EXERCISE_ID);
        verifyNoMoreInteractions(exerciseSetRepository, workoutSessionRepository, exerciseRepository);
    }

    @Test
    void deleteSessionSets_deletesMatchingSets() {
        when(exerciseRepository.findById(EXERCISE_ID)).thenReturn(Optional.of(exercise()));
        when(workoutSessionRepository.findById(SESSION_ID)).thenReturn(Optional.of(workoutSession()));
        when(exerciseSetRepository.deleteAllByWorkoutSession_IdAndExercise_Id(SESSION_ID, EXERCISE_ID)).thenReturn(2L);

        long deleted = exerciseSetService.deleteSessionSets(SESSION_ID, EXERCISE_ID);

        assertThat(deleted).isEqualTo(2L);
        verify(exerciseRepository).findById(EXERCISE_ID);
        verify(workoutSessionRepository).findById(SESSION_ID);
        verify(exerciseSetRepository).deleteAllByWorkoutSession_IdAndExercise_Id(SESSION_ID, EXERCISE_ID);
        verifyNoMoreInteractions(exerciseSetRepository, workoutSessionRepository, exerciseRepository);
    }

    @Test
    void deleteAllExerciseSets_deletesExerciseHistory() {
        when(exerciseRepository.findById(EXERCISE_ID)).thenReturn(Optional.of(exercise()));
        when(exerciseSetRepository.deleteAllByExercise_Id(EXERCISE_ID)).thenReturn(3L);

        long deleted = exerciseSetService.deleteAllExerciseSets(EXERCISE_ID);

        assertThat(deleted).isEqualTo(3L);
        verify(exerciseRepository).findById(EXERCISE_ID);
        verify(exerciseSetRepository).deleteAllByExercise_Id(EXERCISE_ID);
        verifyNoMoreInteractions(exerciseSetRepository, workoutSessionRepository, exerciseRepository);
    }

    @Test
    void deleteSessionSets_throwsWhenExerciseIsMissing() {
        when(exerciseRepository.findById(EXERCISE_ID)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> exerciseSetService.deleteSessionSets(SESSION_ID, EXERCISE_ID));

        assertThat(exception).hasMessage("exercise not found: 2");
        verify(exerciseRepository).findById(EXERCISE_ID);
        verifyNoInteractions(workoutSessionRepository, exerciseSetRepository);
    }

    private static ExerciseSetEntity exerciseSet() {
        ExerciseSetEntity set = new ExerciseSetEntity();
        set.setId(1L);
        set.setReps(10);
        set.setWeight(BigDecimal.valueOf(75));
        set.setSetNumber(1);
        set.setWorkoutOrder(1);
        set.setCreatedAt(Instant.parse("2026-07-15T12:00:00Z"));
        set.setUpdatedAt(Instant.parse("2026-07-15T12:05:00Z"));
        set.setExercise(exercise());
        set.setWorkoutSession(workoutSession());
        return set;
    }

    private static WorkoutSessionEntity workoutSession() {
        WorkoutSessionEntity session = new WorkoutSessionEntity();
        session.setId(SESSION_ID);
        session.setUser(user());
        session.setStartTime(Instant.parse("2026-07-15T12:00:00Z"));
        return session;
    }

    private static ExerciseEntity exercise() {
        ExerciseEntity exercise = new ExerciseEntity();
        exercise.setId(EXERCISE_ID);
        exercise.setName("Bench Press");
        exercise.setMuscleGroup(MuscleGroup.CHEST);
        exercise.setCreatedBy(user());
        return exercise;
    }

    private static UserEntity user() {
        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setEncodedPassword("secret");
        user.setRole(Role.USER);
        return user;
    }
}
