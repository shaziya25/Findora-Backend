
package com.findora.dto;

public record AdminDashboardResponse(
        long totalUsers,
        long totalItems,
        long lostItems,
        long foundItems,
        long reportedToPolice,
        long handedOver,
        long returnedItems
) {}
