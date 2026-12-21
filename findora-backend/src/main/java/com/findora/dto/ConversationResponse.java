
package com.findora.dto;

import java.time.LocalDateTime;

public record ConversationResponse(
        Long id,
        Long itemId,
        String itemName,
        Long otherUserId,
        String otherUserName,
        LocalDateTime createdAt
) {}
