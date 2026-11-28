package org.example.beingfiraibackend.identity.models.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank
        @Email
        String email,

        @NotBlank
        @Size(min = 8,max = 72)
        String password,

        @NotBlank
        @Size(max = 100)
        String first_name,

        @NotBlank
        @Size(max = 100)
        String last_name
) {}