package com.findora.dto;

import com.findora.entity.AppUser;

public record AdminUserResponse(
        Long id,
        String fullName,
        String email,
        String role,
        boolean enabled
) {
    public static AdminUserResponse from(AppUser user) {
        return new AdminUserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isEnabled()
        );
    }
}