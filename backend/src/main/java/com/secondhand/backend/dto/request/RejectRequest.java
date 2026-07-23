package com.secondhand.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RejectRequest(
        @NotBlank(message = "دلیل رد الزامی است") String reason
) {
}
