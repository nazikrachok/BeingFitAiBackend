
package org.example.beingfiraibackend.nutrition.models.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.example.beingfiraibackend.nutrition.entity.MealType;

import java.time.LocalDateTime;

@Data
public class MealRequest {
    @NotNull
    @Positive
    private Long userId;
    @NotNull
    private MealType mealType;
    @NotNull
    @FutureOrPresent
    private LocalDateTime mealDate;
    private String description;
}
