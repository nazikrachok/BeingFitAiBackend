package org.example.beingfiraibackend.fitness.controller;

import org.example.beingfiraibackend.common.exception.GlobalExceptionHandler;
import org.example.beingfiraibackend.fitness.models.response.FoodAnalysisResponse;
import org.example.beingfiraibackend.fitness.models.response.TrainerChatResponse;
import org.example.beingfiraibackend.fitness.models.response.TrainerPlanResponse;
import org.example.beingfiraibackend.fitness.models.response.WorkoutExerciseResponse;
import org.example.beingfiraibackend.fitness.service.FoodService;
import org.example.beingfiraibackend.fitness.service.TrainerService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FitnessControllerTest {

    private final Principal principal = () -> "alex@example.com";

    @Test
    void analyzeFood_shouldReturn200WithNutritionJson() throws Exception {
        FoodService foodService = mock(FoodService.class);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new FoodController(foodService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        MockMultipartFile image = new MockMultipartFile(
                "image", "salad.png", "image/png", new byte[]{1, 2, 3}
        );

        when(foodService.analyzeAndLogFood(eq("alex@example.com"), any()))
                .thenReturn(new FoodAnalysisResponse("Fresh Garden Salad", 240, 12, 18, 14, 280));

        mockMvc.perform(multipart("/api/food/analyze")
                        .file(image)
                        .principal(principal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Fresh Garden Salad"))
                .andExpect(jsonPath("$.calories").value(240.0))
                .andExpect(jsonPath("$.protein").value(12.0))
                .andExpect(jsonPath("$.portion").value(280.0));
    }

    @Test
    void analyzeFood_shouldReturn400WhenImagePartMissing() throws Exception {
        FoodService foodService = mock(FoodService.class);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new FoodController(foodService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(multipart("/api/food/analyze")
                        .principal(principal))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void trainerEndpoints_shouldReturnPlanAndChatReplies() throws Exception {
        TrainerService trainerService = mock(TrainerService.class);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new TrainerController(trainerService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        TrainerPlanResponse plan = new TrainerPlanResponse(
                "Upper body",
                40,
                List.of(new WorkoutExerciseResponse("Push-ups", "3 x 12")),
                "Keep core tight",
                "PLANNED"
        );

        when(trainerService.getTodayPlan("alex@example.com")).thenReturn(plan);
        when(trainerService.chat(eq("alex@example.com"), any()))
                .thenReturn(new TrainerChatResponse("Stay hydrated!"));

        mockMvc.perform(get("/api/trainer/today").principal(principal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("Upper body"))
                .andExpect(jsonPath("$.duration").value(40))
                .andExpect(jsonPath("$.status").value("PLANNED"))
                .andExpect(jsonPath("$.exercises[0].name").value("Push-ups"));

        mockMvc.perform(post("/api/trainer/chat")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Any water tips?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply").value("Stay hydrated!"));
    }

    @Test
    void trainerChat_shouldReturn400WhenMessageBlank() throws Exception {
        TrainerService trainerService = mock(TrainerService.class);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new TrainerController(trainerService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(post("/api/trainer/chat")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }
}
