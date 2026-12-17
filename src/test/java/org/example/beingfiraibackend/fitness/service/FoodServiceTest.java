package org.example.beingfiraibackend.fitness.service;

import org.example.beingfiraibackend.fitness.entity.MealLog;
import org.example.beingfiraibackend.fitness.models.response.FoodAnalysisResponse;
import org.example.beingfiraibackend.fitness.repository.MealLogRepository;
import org.example.beingfiraibackend.identity.entity.User;
import org.example.beingfiraibackend.identity.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FoodServiceTest {

    @Mock
    private MealLogRepository mealLogRepository;

    @Mock
    private UserService userService;

    @Mock
    private AiAssistantService aiAssistantService;

    @InjectMocks
    private FoodService foodService;

    @Test
    void analyzeAndLogFood_shouldAnalyzeAndPersistMealLog() {
        User user = new User();
        user.setEmail("alex@example.com");

        MockMultipartFile image = new MockMultipartFile(
                "image",
                "chicken_bowl.jpg",
                "image/jpeg",
                new byte[]{1, 2, 3}
        );

        FoodAnalysisResponse expected = new FoodAnalysisResponse("Grilled Chicken Breast", 330, 42, 4, 14, 220);

        when(userService.getByEmail("alex@example.com")).thenReturn(user);
        when(aiAssistantService.analyzeFoodImage(image)).thenReturn(expected);

        FoodAnalysisResponse actual = foodService.analyzeAndLogFood("alex@example.com", image);

        assertEquals(expected, actual);

        ArgumentCaptor<MealLog> captor = ArgumentCaptor.forClass(MealLog.class);
        verify(mealLogRepository).save(captor.capture());

        MealLog saved = captor.getValue();
        assertSame(user, saved.getUser());
        assertEquals("Grilled Chicken Breast", saved.getName());
        assertEquals(330, saved.getCalories());
        assertEquals(42, saved.getProteinGrams());
        assertEquals(220, saved.getPortionGrams());
        assertNotNull(saved.getLoggedAt());
    }

    @Test
    void analyzeAndLogFood_shouldThrowWhenImageIsEmpty() {
        MockMultipartFile emptyFile = new MockMultipartFile("image", "empty.jpg", "image/jpeg", new byte[0]);

        assertThrows(IllegalArgumentException.class,
                () -> foodService.analyzeAndLogFood("alex@example.com", emptyFile));

        verifyNoInteractions(mealLogRepository, aiAssistantService);
    }

    @Test
    void analyzeAndLogFood_shouldThrowWhenContentTypeIsNotImage() {
        MockMultipartFile textFile = new MockMultipartFile("image", "notes.txt", "text/plain", "hello".getBytes());

        assertThrows(IllegalArgumentException.class,
                () -> foodService.analyzeAndLogFood("alex@example.com", textFile));

        verifyNoInteractions(mealLogRepository, aiAssistantService);
    }
}
