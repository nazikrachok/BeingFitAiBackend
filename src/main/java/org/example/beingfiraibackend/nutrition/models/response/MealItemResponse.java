package org.example.beingfiraibackend.nutrition.models.response;

import java.math.BigDecimal;

public record MealItemResponse(
        Long id,
        Long mealId,
        Long foodId,
        String foodName,
        BigDecimal quantityGrams
) {
}
