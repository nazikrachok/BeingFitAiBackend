package org.example.beingfiraibackend.fitness.models.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class HydrationRequest {
    @NotNull
    @Positive
    private Double liters;
}
