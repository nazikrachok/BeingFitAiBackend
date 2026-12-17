package org.example.beingfiraibackend.fitness.models.response;

public record FoodAnalysisResponse(
        String name,
        double calories,
        double protein,
        double carbs,
        double fat,
        double portion
) {
}
