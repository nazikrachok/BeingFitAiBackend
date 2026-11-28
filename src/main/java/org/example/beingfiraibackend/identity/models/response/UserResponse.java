package org.example.beingfiraibackend.identity.models.response;

public record UserResponse(
        Long id,
        String email,
        String first_name,
        String last_name,
        boolean enabled
) {
}
