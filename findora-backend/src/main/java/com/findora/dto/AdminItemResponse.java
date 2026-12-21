
package com.findora.dto;

import com.findora.entity.LostItem;
import java.time.LocalDate;

public record AdminItemResponse(
        Long id,
        String itemName,
        String description,
        String category,
        String location,
        LocalDate dateLost,
        String status,
        String trackingStatus,
        String imageUrl,
        Long ownerId,
        String ownerName,
        String ownerEmail,
        boolean valuableItem
) {
    public static AdminItemResponse from(LostItem item) {
        return new AdminItemResponse(
                item.getId(),
                item.getItemName(),
                item.getDescription(),
                item.getCategory(),
                item.getLocation(),
                item.getDateLost(),
                item.getStatus(),
                item.getTrackingStatus(),
                item.getImageUrl(),
                item.getUser() != null ? item.getUser().getId() : null,
                item.getUser() != null ? item.getUser().getFullName() : null,
                item.getUser() != null ? item.getUser().getEmail() : null,
                item.isValuableItem()
        );
    }
}
