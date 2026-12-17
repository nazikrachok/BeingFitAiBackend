package org.example.beingfiraibackend.fitness.service;

import lombok.RequiredArgsConstructor;
import org.example.beingfiraibackend.fitness.entity.MealLog;
import org.example.beingfiraibackend.fitness.entity.WorkoutPlan;
import org.example.beingfiraibackend.fitness.entity.WorkoutStatus;
import org.example.beingfiraibackend.fitness.models.response.DashboardResponse;
import org.example.beingfiraibackend.fitness.repository.MealLogRepository;
import org.example.beingfiraibackend.fitness.repository.WorkoutPlanRepository;
import org.example.beingfiraibackend.identity.entity.User;
import org.example.beingfiraibackend.identity.service.UserService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final MealLogRepository mealLogRepository;
    private final WorkoutPlanRepository workoutPlanRepository;
    private final HydrationService hydrationService;
    private final UserService userService;

    public DashboardResponse getTodayDashboard(String email) {
        User user = userService.getByEmail(email);
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        List<MealLog> todayMeals = mealLogRepository
                .findAllByUser_IdAndLoggedAtBetweenOrderByLoggedAtDesc(user.getId(), startOfDay, endOfDay);

        double caloriesIntake = roundTwoDecimals(todayMeals.stream()
                .mapToDouble(MealLog::getCalories)
                .sum());
        double proteinGrams = roundTwoDecimals(todayMeals.stream()
                .mapToDouble(MealLog::getProteinGrams)
                .sum());

        double waterLiters = hydrationService.getTodayWaterLiters(user.getId());

        int workoutMinutes = workoutPlanRepository
                .findAllByUser_IdAndScheduledDate(user.getId(), today)
                .stream()
                .filter(plan -> plan.getStatus() == WorkoutStatus.IN_PROGRESS
                        || plan.getStatus() == WorkoutStatus.COMPLETED)
                .mapToInt(WorkoutPlan::getDurationMinutes)
                .sum();

        int caloriesGoal = user.getCaloriesGoal();
        double waterGoal = user.getWaterGoalLiters();
        String aiAdvice = buildAdvice(caloriesGoal - caloriesIntake, waterGoal - waterLiters);

        return new DashboardResponse(
                caloriesIntake,
                caloriesGoal,
                waterLiters,
                proteinGrams,
                workoutMinutes,
                aiAdvice
        );
    }

    private String buildAdvice(double remainingCalories, double remainingWater) {
        String caloriePart;
        if (remainingCalories > 300) {
            caloriePart = String.format("You have %.0f kcal left today—aim for a balanced high-protein meal.", remainingCalories);
        } else if (remainingCalories >= 0) {
            caloriePart = String.format("Almost at your calorie target with %.0f kcal remaining.", remainingCalories);
        } else {
            caloriePart = String.format("You are %.0f kcal over your daily goal—keep later snacks light.", Math.abs(remainingCalories));
        }

        String waterPart;
        if (remainingWater > 0.2) {
            waterPart = String.format("Drink %.1f L more water to reach your hydration goal.", remainingWater);
        } else {
            waterPart = "Great job hitting your hydration goal today!";
        }

        return caloriePart + " " + waterPart;
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
