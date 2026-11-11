package com.example.vessel.controller;
import com.example.vessel.entity.ExerciseEntity;
import com.example.vessel.entity.enums.MuscleGroup;
import com.example.vessel.service.ExerciseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@AutoConfigureMockMvc
@WebMvcTest(controllers = ExerciseController.class)
public class ExerciseControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private ExerciseService exerciseService;

    @Test
    void getAllExercises_success() throws Exception {
        // given
        ExerciseEntity exercise1 = createTestExercise(
                1L,
                "Push Up",
                MuscleGroup.CHEST
        );
        ExerciseEntity exercise2 = createTestExercise(
                2L,
                "Lat Pulldown",
                MuscleGroup.CHEST
        );
        ExerciseEntity exercise3 = createTestExercise(
                3L,
                "Barbell Curl",
                MuscleGroup.BICEPS
        );
        List <ExerciseEntity> exercises = List.of(exercise1,exercise2,exercise3);
        // when
        when(exerciseService.getAllExercises(1L)).thenReturn(exercises);
        // then
        mockMvc.perform(get("/api/exercises/all").param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Push Up"))
                .andExpect(jsonPath("$[1].name").value("Lat Pulldown"))
                .andExpect(jsonPath("$[2].name").value("Barbell Curl"));
    }
    @Test
    void getAllExercises_failure() throws Exception {
        // when
        when(exerciseService.getAllExercises(1L)).thenThrow(new IllegalArgumentException("user not found"));
        mockMvc.perform(get("/api/exercises/all").param("userId", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("user not found"));
    }


    private ExerciseEntity createTestExercise(Long workoutId, String exercise, MuscleGroup muscleGroup) {
        ExerciseEntity e =  new ExerciseEntity();
        e.setId(workoutId);
        e.setName(exercise);
        e.setMuscleGroup(muscleGroup);
        return e;
    }
}
