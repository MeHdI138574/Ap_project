package com.secondhand.backend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RatingRequest(
        @NotNull(message = "امتیاز الزامی است") @Min(value = 1, message = "امتیاز باید بین ۱ تا ۵ باشد") @Max(value = 5, message = "امتیاز باید بین ۱ تا ۵ باشد") Integer score,
        String comment
) {
}
