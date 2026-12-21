
package com.findora.controller;

import com.findora.dto.AdminItemResponse;
import com.findora.dto.AdminDashboardResponse;
import com.findora.entity.LostItem;
import com.findora.service.AdminService;
import com.findora.service.LostItemService;
import com.findora.dto.AdminUserResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import com.findora.dto.AdminUserResponse;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final LostItemService lostItemService;

    public AdminController(
            AdminService adminService,
            LostItemService lostItemService) {
        this.adminService = adminService;
        this.lostItemService = lostItemService;
    }

    // ADMIN DASHBOARD STATISTICS
    @GetMapping("/dashboard")
    public AdminDashboardResponse getDashboard() {
        return adminService.getDashboardStats();
    }

    // GET ALL ITEMS
    @GetMapping("/items")
    public List<AdminItemResponse> getAllItems() {
        return lostItemService.getAllItemsForAdmin()
                .stream()
                .map(AdminItemResponse::from)
                .toList();
    }

    // UPDATE ANY ITEM'S TRACKING STATUS
    @PutMapping("/items/{id}/tracking-status")
    public LostItem updateTrackingStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        return lostItemService.updateTrackingStatusForAdmin(
                id,
                request.get("trackingStatus")
        );
    }

    // DELETE ANY ITEM
    @DeleteMapping("/items/{id}")
    public Map<String, String> deleteItem(@PathVariable Long id) {

        lostItemService.deleteItemForAdmin(id);

        return Map.of("message", "Item deleted successfully");
    }

    // GET ALL USERS
    @GetMapping("/users")
    public List<AdminUserResponse> getAllUsers() {
        return adminService.getAllUsers();
    }

    // ACTIVATE / DEACTIVATE USER
    @PutMapping("/users/{id}/status")
    public AdminUserResponse updateUserStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> request
    ) {
        Boolean enabled = request.get("enabled");

        if (enabled == null) {
            throw new IllegalArgumentException("Account status is required");
        }

        return adminService.updateUserStatus(id, enabled);
    }

}
