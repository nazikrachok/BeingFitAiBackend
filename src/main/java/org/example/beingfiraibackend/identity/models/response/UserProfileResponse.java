package org.example.beingfiraibackend.identity.models.response;

public record UserProfileResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        Integer caloriesGoal,
        Double waterGoalLiters
) {
}
