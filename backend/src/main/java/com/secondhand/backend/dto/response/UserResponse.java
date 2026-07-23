package com.secondhand.backend.dto.response;

public record UserResponse(
        Long id,
        String username,
        String fullName,
        String phoneNumber,
        String email,
        String role,
        String status,
        double averageRating,
        long ratingCount
) {
}
