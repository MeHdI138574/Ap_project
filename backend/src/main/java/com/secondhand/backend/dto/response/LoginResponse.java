package com.secondhand.backend.dto.response;

public record LoginResponse(
        String token,
        Long userId,
        String username,
        String fullName,
        String role
) {
}
