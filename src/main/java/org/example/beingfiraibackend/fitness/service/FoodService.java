package org.example.beingfiraibackend.fitness.service;

import lombok.RequiredArgsConstructor;
import org.example.beingfiraibackend.fitness.entity.MealLog;
import org.example.beingfiraibackend.fitness.models.response.FoodAnalysisResponse;
import org.example.beingfiraibackend.fitness.repository.MealLogRepository;
import org.example.beingfiraibackend.identity.entity.User;
import org.example.beingfiraibackend.identity.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class FoodService {

    private final MealLogRepository mealLogRepository;
    private final UserService userService;
    private final AiAssistantService aiAssistantService;

    public FoodAnalysisResponse analyzeAndLogFood(String email, MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("Image file must not be empty");
        }
        String contentType = image.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Uploaded file must be an image");
        }

        User user = userService.getByEmail(email);
        FoodAnalysisResponse analysis = aiAssistantService.analyzeFoodImage(image);

        MealLog mealLog = new MealLog();
        mealLog.setUser(user);
        mealLog.setName(analysis.name());
        mealLog.setPortionGrams(analysis.portion());
        mealLog.setCalories(analysis.calories());
        mealLog.setProteinGrams(analysis.protein());
        mealLog.setCarbsGrams(analysis.carbs());
        mealLog.setFatGrams(analysis.fat());
        mealLog.setLoggedAt(LocalDateTime.now());

        mealLogRepository.save(mealLog);
        return analysis;
    }
}
