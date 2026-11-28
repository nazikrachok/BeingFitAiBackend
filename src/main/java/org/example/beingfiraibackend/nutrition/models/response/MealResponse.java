
package org.example.beingfiraibackend.nutrition.models.response;

import org.example.beingfiraibackend.nutrition.entity.MealType;

import java.time.LocalDateTime;

public record MealResponse(
        Long id,
        Long userId,
        MealType mealType,
        LocalDateTime mealDate,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
