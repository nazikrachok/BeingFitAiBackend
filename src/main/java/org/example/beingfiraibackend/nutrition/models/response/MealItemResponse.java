package org.example.beingfiraibackend.nutrition.models.response;

import jakarta.persistence.*;
import org.example.beingfiraibackend.nutrition.entity.Food;
import org.example.beingfiraibackend.nutrition.entity.Meal;

import java.math.BigDecimal;

public record MealItemResponse(
        Long id,
        Meal meal,
        Food food,
        BigDecimal quantityGrams
) {
}
