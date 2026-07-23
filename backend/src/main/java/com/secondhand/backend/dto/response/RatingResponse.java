package com.secondhand.backend.dto.response;

import java.time.LocalDateTime;

public record RatingResponse(
        Long id,
        int score,
        String comment,
        String raterUsername,
        LocalDateTime createdAt
) {
}
