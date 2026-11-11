package com.example.vessel.service;

import com.example.vessel.entity.UserEntity;
import com.example.vessel.entity.WorkoutSessionEntity;
import com.example.vessel.entity.enums.Role;
import com.example.vessel.repository.UserRepository;
import com.example.vessel.repository.WorkoutSessionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkoutSessionServiceTest {

    private static final Long USER_ID = 1L;

    @Mock
    private WorkoutSessionRepository workoutSessionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private WorkoutSessionService workoutSessionService;

    @Test
    void getWorkoutSessions_returnsSessionsForExistingUser() {
        List<WorkoutSessionEntity> sessions = List.of(session());
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(workoutSessionRepository.findAllByUser_IdOrderByStartTimeDesc(USER_ID)).thenReturn(sessions);

        List<WorkoutSessionEntity> result = workoutSessionService.getWorkoutSessions(USER_ID);

        assertThat(result).isEqualTo(sessions);
        verify(userRepository).existsById(USER_ID);
        verify(workoutSessionRepository).findAllByUser_IdOrderByStartTimeDesc(USER_ID);
        verifyNoMoreInteractions(workoutSessionRepository, userRepository);
    }

    @Test
    void getWorkoutSessions_throwsWhenUserIsMissing() {
        when(userRepository.existsById(USER_ID)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> workoutSessionService.getWorkoutSessions(USER_ID));

        assertThat(exception).hasMessage("user not found");
        verify(userRepository).existsById(USER_ID);
        verifyNoInteractions(workoutSessionRepository);
    }

    @Test
    void findCurrentSession_returnsCurrentSessionWhenPresent() {
        WorkoutSessionEntity current = session();
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(workoutSessionRepository.findFirstByUser_IdAndEndTimeIsNullOrderByStartTimeDesc(USER_ID))
                .thenReturn(Optional.of(current));

        Optional<WorkoutSessionEntity> result = workoutSessionService.findCurrentSession(USER_ID);

        assertThat(result).containsSame(current);
        verify(userRepository).existsById(USER_ID);
        verify(workoutSessionRepository).findFirstByUser_IdAndEndTimeIsNullOrderByStartTimeDesc(USER_ID);
        verifyNoMoreInteractions(workoutSessionRepository, userRepository);
    }

    @Test
    void startSession_createsSessionWhenNoneIsActive() {
        UserEntity user = user();
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(workoutSessionRepository.findFirstByUser_IdAndEndTimeIsNullOrderByStartTimeDesc(USER_ID))
                .thenReturn(Optional.empty());
        when(workoutSessionRepository.save(any(WorkoutSessionEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        WorkoutSessionEntity result = workoutSessionService.startSession(USER_ID);

        ArgumentCaptor<WorkoutSessionEntity> captor = ArgumentCaptor.forClass(WorkoutSessionEntity.class);
        verify(workoutSessionRepository).save(captor.capture());
        WorkoutSessionEntity saved = captor.getValue();

        assertThat(saved.getUser()).isSameAs(user);
        assertThat(saved.getStartTime()).isNotNull();
        assertThat(saved.getEndTime()).isNull();
        assertThat(result).isSameAs(saved);
        verify(userRepository).findById(USER_ID);
        verify(userRepository).existsById(USER_ID);
        verify(workoutSessionRepository).findFirstByUser_IdAndEndTimeIsNullOrderByStartTimeDesc(USER_ID);
        verifyNoMoreInteractions(workoutSessionRepository, userRepository);
    }

    @Test
    void startSession_throwsWhenActiveSessionExists() {
        UserEntity user = user();
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(workoutSessionRepository.findFirstByUser_IdAndEndTimeIsNullOrderByStartTimeDesc(USER_ID))
                .thenReturn(Optional.of(session()));

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> workoutSessionService.startSession(USER_ID));

        assertThat(exception).hasMessage("Active session already exists");
        verify(userRepository).findById(USER_ID);
        verify(userRepository).existsById(USER_ID);
        verify(workoutSessionRepository).findFirstByUser_IdAndEndTimeIsNullOrderByStartTimeDesc(USER_ID);
        verify(workoutSessionRepository, never()).save(any(WorkoutSessionEntity.class));
        verifyNoMoreInteractions(workoutSessionRepository, userRepository);
    }

    @Test
    void endSession_setsEndTimeForCurrentSession() {
        WorkoutSessionEntity current = session();
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(workoutSessionRepository.findFirstByUser_IdAndEndTimeIsNullOrderByStartTimeDesc(USER_ID))
                .thenReturn(Optional.of(current));
        when(workoutSessionRepository.save(any(WorkoutSessionEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        WorkoutSessionEntity result = workoutSessionService.endSession(USER_ID);

        ArgumentCaptor<WorkoutSessionEntity> captor = ArgumentCaptor.forClass(WorkoutSessionEntity.class);
        verify(workoutSessionRepository).save(captor.capture());
        WorkoutSessionEntity saved = captor.getValue();

        assertThat(saved.getEndTime()).isNotNull();
        assertThat(result).isSameAs(saved);
        verify(userRepository, times(2)).existsById(USER_ID);
        verify(workoutSessionRepository).findFirstByUser_IdAndEndTimeIsNullOrderByStartTimeDesc(USER_ID);
        verifyNoMoreInteractions(workoutSessionRepository, userRepository);
    }

    @Test
    void endSession_throwsWhenNoActiveSessionExists() {
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(workoutSessionRepository.findFirstByUser_IdAndEndTimeIsNullOrderByStartTimeDesc(USER_ID))
                .thenReturn(Optional.empty());

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> workoutSessionService.endSession(USER_ID));

        assertThat(exception).hasMessage("No active session found");
        verify(userRepository, times(2)).existsById(USER_ID);
        verify(workoutSessionRepository).findFirstByUser_IdAndEndTimeIsNullOrderByStartTimeDesc(USER_ID);
        verify(workoutSessionRepository, never()).save(any(WorkoutSessionEntity.class));
        verifyNoMoreInteractions(workoutSessionRepository, userRepository);
    }

    private static WorkoutSessionEntity session() {
        WorkoutSessionEntity session = new WorkoutSessionEntity();
        session.setId(1L);
        session.setStartTime(Instant.parse("2026-07-15T12:00:00Z"));
        session.setEndTime(null);
        session.setUser(user());
        return session;
    }

    private static UserEntity user() {
        UserEntity user = new UserEntity();
        user.setId(USER_ID);
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setEncodedPassword("secret");
        user.setRole(Role.USER);
        return user;
    }
}
