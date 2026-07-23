package com.secondhand.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

public record MessageRequest(
        @NotBlank(message = "متن پیام الزامی است") String content
) {
}
