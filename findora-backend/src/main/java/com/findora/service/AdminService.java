
package com.findora.service;

import com.findora.dto.AdminDashboardResponse;
import com.findora.dto.AdminUserResponse;
import com.findora.entity.AppUser;
import com.findora.exception.ResourceNotFoundException;
import com.findora.repository.AppUserRepository;
import com.findora.repository.LostItemRepository;
import com.findora.dto.AdminUserResponse;
import com.findora.entity.AppUser;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final AppUserRepository userRepository;
    private final LostItemRepository itemRepository;

    public AdminService(
            AppUserRepository userRepository,
            LostItemRepository itemRepository) {
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
    }

    public AdminDashboardResponse getDashboardStats() {
        return new AdminDashboardResponse(
                userRepository.count(),
                itemRepository.count(),
                itemRepository.countByStatusIgnoreCase("LOST"),
                itemRepository.countByStatusIgnoreCase("FOUND"),
                itemRepository.countByTrackingStatusIgnoreCase("REPORTED_TO_POLICE"),
                itemRepository.countByTrackingStatusIgnoreCase("HANDED_OVER"),
                itemRepository.countByTrackingStatusIgnoreCase("RETURNED")
        );
    }

    // ADMIN: Get all registered users
    public List<AdminUserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(AdminUserResponse::from)
                .toList();
    }

    // ADMIN: Activate or deactivate a user
    public AdminUserResponse updateUserStatus(Long id, boolean enabled) {

        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));

        // Protect admin accounts from accidental deactivation
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Admin accounts cannot be deactivated here."
            );
        }

        user.setEnabled(enabled);

        return AdminUserResponse.from(userRepository.save(user));
    }
}
