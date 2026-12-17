package org.example.beingfiraibackend.fitness.models.request;

import jakarta.validation.constraints.NotBlank;

public record TrainerChatRequest(
        @NotBlank
        String message
) {
}
