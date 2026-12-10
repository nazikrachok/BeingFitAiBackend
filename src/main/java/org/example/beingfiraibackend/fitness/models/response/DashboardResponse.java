package org.example.beingfiraibackend.fitness.models.response;

public record DashboardResponse(
        double caloriesIntake,
        int caloriesGoal,
        double waterLiters,
        double proteinGrams,
        int workoutMinutes,
        String aiAdvice
) {
}
