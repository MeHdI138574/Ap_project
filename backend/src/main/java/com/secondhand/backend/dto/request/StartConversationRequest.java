package com.secondhand.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StartConversationRequest(
        @NotNull(message = "شناسه آگهی الزامی است") Long advertisementId,
        @NotBlank(message = "متن پیام اول الزامی است") String message
) {
}
