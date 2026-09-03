package com.example.vessel.service;

import com.example.vessel.entity.ExerciseEntity;
import com.example.vessel.entity.UserEntity;
import com.example.vessel.entity.enums.MuscleGroup;
import com.example.vessel.entity.enums.Role;
import com.example.vessel.repository.ExerciseRepository;
import com.example.vessel.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class  ExerciseServiceTest {

    private static final Long USER_ID = 1L;

    @Mock
    private ExerciseRepository exerciseRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ExerciseService exerciseService;

    /*
        * Test get all exercises for a mock user
        * valid user id, and exercises according to that user id
     */
    @Test
    void getAllExercises_returnsVisibleExercisesForExistingUser() {
        List<ExerciseEntity> exercises = List.of(exercise("Push Up", MuscleGroup.CHEST));
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(exerciseRepository.findVisibleExercises(USER_ID)).thenReturn(exercises);

        List<ExerciseEntity> result = exerciseService.getAllExercises(USER_ID);

        assertThat(result).isEqualTo(exercises);
        verify(userRepository).existsById(USER_ID);
        verify(exerciseRepository).findVisibleExercises(USER_ID);
        verifyNoMoreInteractions(exerciseRepository, userRepository);
    }

    /*
        * Test get all exercises for a mock user
        * invalid user id, and verifies proper error handling when user is not found
     */
    @Test
    void getAllExercises_throwsWhenUserIsMissing() {
        when(userRepository.existsById(USER_ID)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> exerciseService.getAllExercises(USER_ID));

        assertThat(exception).hasMessage("user not found");
        verify(userRepository).existsById(USER_ID);
        verifyNoInteractions(exerciseRepository);
    }

    /*
        * Test create exercise for a mock user
        * valid user id, and verifies that the exercise is created and saved with normalized name and correct muscle group.
     */
    @Test
    void createExercise_savesNormalizedExerciseForExistingUser() {
        UserEntity user = user(USER_ID);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(exerciseRepository.save(org.mockito.ArgumentMatchers.any(ExerciseEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Note: name has whitespaces that are expected to be trimmed
        ExerciseEntity result = exerciseService.createExercise(USER_ID, MuscleGroup.CHEST, "  Bench Press  ");

        ArgumentCaptor<ExerciseEntity> captor = ArgumentCaptor.forClass(ExerciseEntity.class);
        verify(exerciseRepository).save(captor.capture());
        ExerciseEntity saved = captor.getValue();

        assertThat(saved.getCreatedBy()).isSameAs(user);
        assertThat(saved.getName()).isEqualTo("Bench Press");
        assertThat(saved.getMuscleGroup()).isEqualTo(MuscleGroup.CHEST);
        assertThat(result).isSameAs(saved);
        verify(userRepository).findById(USER_ID);
        verifyNoMoreInteractions(exerciseRepository, userRepository);
    }

    /*
        * Test create exercise for a mock user
        * invalid user id, and verifies proper error handling when user is not found
     */
    @Test
    void createExercise_throwsWhenUserIsMissing() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> exerciseService.createExercise(USER_ID, MuscleGroup.CHEST, "Bench Press"));

        assertThat(exception).hasMessage("user not found");
        verify(userRepository).findById(USER_ID);
        verifyNoInteractions(exerciseRepository);
    }

    /*
        * Test creates a user made exercise
        * valid user id, and verifies that the exercise is created and saved with normalized name and correct muscle group.
     */
    @Test
    void findByName_returnsUserSpecificMatchBeforeGlobalMatch() {
        ExerciseEntity userExercise = exercise("Bench Press", MuscleGroup.CHEST);
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        // Searches with lowercase
        when(exerciseRepository.findByNameIgnoreCaseAndCreatedBy_Id("bench press", USER_ID))
                .thenReturn(Optional.of(userExercise));

        // calls with whitespace and mixed case
        Optional<ExerciseEntity> result = exerciseService.findByName("  bench press  ", USER_ID);

        assertThat(result).containsSame(userExercise);
        verify(userRepository).existsById(USER_ID);
        verify(exerciseRepository).findByNameIgnoreCaseAndCreatedBy_Id("bench press", USER_ID);
        verifyNoMoreInteractions(exerciseRepository, userRepository);
    }

    /*
        * Test creates a user made exercise
        * valid user id, and verifies that the exercise is created and saved with normalized name and correct muscle group.
     */
    @Test
    void findByName_fallsBackToGlobalExerciseWhenUserMatchIsMissing() {
        ExerciseEntity globalExercise = exercise("Bench Press", MuscleGroup.CHEST);
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(exerciseRepository.findByNameIgnoreCaseAndCreatedBy_Id("Bench Press", USER_ID))
                .thenReturn(Optional.empty());
        when(exerciseRepository.findByNameIgnoreCaseAndCreatedByIsNull("Bench Press"))
                .thenReturn(Optional.of(globalExercise));

        Optional<ExerciseEntity> result = exerciseService.findByName("Bench Press", USER_ID);

        assertThat(result).containsSame(globalExercise);
        verify(userRepository).existsById(USER_ID);
        verify(exerciseRepository).findByNameIgnoreCaseAndCreatedBy_Id("Bench Press", USER_ID);
        verify(exerciseRepository).findByNameIgnoreCaseAndCreatedByIsNull("Bench Press");
        verifyNoMoreInteractions(exerciseRepository, userRepository);
    }

    /*
        * Test creates a user made exercise
        * invalid user id, and verifies proper error handling when user is not found
     */
    @Test
    void findByName_throwsWhenUserIsMissing() {
        when(userRepository.existsById(USER_ID)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> exerciseService.findByName("Bench Press", USER_ID));

        assertThat(exception).hasMessage("user not found");
        verify(userRepository).existsById(USER_ID);
        verifyNoInteractions(exerciseRepository);
    }

    /*
        * Test get all exercises by muscle group for a mock user
        * valid user id, and verifies that the exercises are returned for the specified muscle group.
     */
    @Test
    void getAllExercisesByMuscleGroup_returnsMatchingExercisesForExistingUser() {
        List<ExerciseEntity> exercises = List.of(exercise("Bench Press", MuscleGroup.CHEST));
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(exerciseRepository.findVisibleExercisesByMuscleGroup(USER_ID, MuscleGroup.CHEST)).thenReturn(exercises);

        List<ExerciseEntity> result = exerciseService.getAllExercisesByMuscleGroup(USER_ID, MuscleGroup.CHEST);

        assertThat(result).isEqualTo(exercises);
        verify(userRepository).existsById(USER_ID);
        verify(exerciseRepository).findVisibleExercisesByMuscleGroup(USER_ID, MuscleGroup.CHEST);
        verifyNoMoreInteractions(exerciseRepository, userRepository);
    }

    /*
        * Test gets an exercise by name for a mock user
        * valid user id, and verifies that the exercise is returned when found.
     */
    @Test
    void getExercise_returnsExerciseWhenFound() {
        ExerciseEntity exercise = exercise("Bench Press", MuscleGroup.CHEST);
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(exerciseRepository.findByNameIgnoreCaseAndCreatedBy_Id("bench press", USER_ID))
                .thenReturn(Optional.of(exercise));

        ExerciseEntity result = exerciseService.getExercise("  bench press  ", USER_ID);

        assertThat(result).isSameAs(exercise);
        verify(userRepository).existsById(USER_ID);
        verify(exerciseRepository).findByNameIgnoreCaseAndCreatedBy_Id("bench press", USER_ID);
        verifyNoMoreInteractions(exerciseRepository, userRepository);
    }
    /*
        * Test gets an exercise by name for a mock user
        * invalid user id, and verifies proper error handling when exercise is not found.
     */
    @Test
    void getExercise_throwsWhenNoExerciseMatches() {
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(exerciseRepository.findByNameIgnoreCaseAndCreatedBy_Id("Bench Press", USER_ID))
                .thenReturn(Optional.empty());
        when(exerciseRepository.findByNameIgnoreCaseAndCreatedByIsNull("Bench Press"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> exerciseService.getExercise("Bench Press", USER_ID));

        assertThat(exception).hasMessage("exercise not found");
        verify(userRepository).existsById(USER_ID);
        verify(exerciseRepository).findByNameIgnoreCaseAndCreatedBy_Id("Bench Press", USER_ID);
        verify(exerciseRepository).findByNameIgnoreCaseAndCreatedByIsNull("Bench Press");
        verifyNoMoreInteractions(exerciseRepository, userRepository);
    }

    @Test
    void searchExercises_returnsAllExercisesForBlankQuery() {
        List<ExerciseEntity> exercises = List.of(exercise("Bench Press", MuscleGroup.CHEST));
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(exerciseRepository.findVisibleExercises(USER_ID)).thenReturn(exercises);

        List<ExerciseEntity> result = exerciseService.searchExercises("   ", USER_ID);

        assertThat(result).isEqualTo(exercises);
        verify(userRepository, times(2)).existsById(USER_ID);
        verify(exerciseRepository).findVisibleExercises(USER_ID);
        verifyNoMoreInteractions(exerciseRepository, userRepository);
    }

    /*
        * Test searches exercises for a mock user
        * valid user id, and verifies that the search is performed with trimmed query.
     */
    @Test
    void searchExercises_trimsAndSearchesForNonBlankQuery() {
        List<ExerciseEntity> exercises = List.of(exercise("Bench Press", MuscleGroup.CHEST));
        when(userRepository.existsById(USER_ID)).thenReturn(true);
        when(exerciseRepository.searchVisibleExercises(USER_ID, "Bench"))
                .thenReturn(exercises);

        List<ExerciseEntity> result = exerciseService.searchExercises("  Bench  ", USER_ID);

        assertThat(result).isEqualTo(exercises);
        verify(userRepository).existsById(USER_ID);
        verify(exerciseRepository).searchVisibleExercises(USER_ID, "Bench");
        verifyNoMoreInteractions(exerciseRepository, userRepository);
    }

    /*
        * Test searches exercises for a mock user
        * invalid user id, and verifies proper error handling when user is not found.
     */
    @Test
    void searchExercises_throwsWhenUserIsMissing() {
        when(userRepository.existsById(USER_ID)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> exerciseService.searchExercises("Bench", USER_ID));

        assertThat(exception).hasMessage("user not found");
        verify(userRepository).existsById(USER_ID);
        verifyNoInteractions(exerciseRepository);
    }

    private static ExerciseEntity exercise(String name, MuscleGroup muscleGroup) {
        ExerciseEntity exercise = new ExerciseEntity();
        exercise.setName(name);
        exercise.setMuscleGroup(muscleGroup);
        return exercise;
    }

    private static UserEntity user(Long id) {
        UserEntity user = new UserEntity();
        user.setId(id);
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setEncodedPassword("secret");
        user.setRole(Role.USER);
        return user;
    }
}
