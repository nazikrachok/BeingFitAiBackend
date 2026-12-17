package org.example.beingfiraibackend.identity.models.request;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserProfileRequest {
    @Size(max = 255)
    private String firstName;

    @Size(max = 255)
    private String lastName;

    @Positive
    private Integer caloriesGoal;

    @Positive
    private Double waterGoalLiters;
}
