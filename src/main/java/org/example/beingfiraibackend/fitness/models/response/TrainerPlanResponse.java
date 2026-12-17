package org.example.beingfiraibackend.fitness.models.response;

import java.util.List;

public record TrainerPlanResponse(
        String type,
        int duration,
        List<WorkoutExerciseResponse> exercises,
        String aiTip,
        String status
) {
}
