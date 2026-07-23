package com.secondhand.backend.dto.response;

import java.time.LocalDateTime;

public record ConversationResponse(
        Long id,
        Long advertisementId,
        String advertisementTitle,
        Long otherUserId,
        String otherUsername,
        String lastMessage,
        LocalDateTime lastMessageAt
) {
}
