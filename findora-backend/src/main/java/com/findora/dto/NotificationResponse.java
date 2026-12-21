
package com.findora.dto;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        String title,
        String message,
        String type,
        Long relatedItemId,
        Long relatedConversationId,
        boolean read,
        LocalDateTime createdAt
) {
}
