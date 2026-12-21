
package com.findora.controller;

import com.findora.entity.LostItem;
import com.findora.service.LostItemService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/lost-items")
@CrossOrigin(origins = "http://localhost:5173")
public class LostItemController {

    private final LostItemService lostItemService;

    public LostItemController(LostItemService lostItemService) {
        this.lostItemService = lostItemService;
    }

    // Add item and automatically identify its owner
    @PostMapping
    public LostItem addLostItem(
            @Valid @RequestBody LostItem lostItem,
            Authentication authentication) {

        String email = authentication.getName();

        return lostItemService.addLostItem(lostItem, email);
    }

    @GetMapping
    public List<LostItem> getAllLostItems() {
        return lostItemService.getAllLostItems();
    }

    // Get only the logged-in user's items
    @GetMapping("/my-items")
    public List<LostItem> getMyItems(Authentication authentication) {
        return lostItemService.getMyItems(authentication.getName());
    }


    @PutMapping("/{id}")
    public LostItem updateLostItem(
            @PathVariable Long id,
            @Valid @RequestBody LostItem updatedItem,
            Authentication authentication) {

        String email = authentication.getName();

        return lostItemService.updateLostItem(id, updatedItem, email);
    }

    @DeleteMapping("/{id}")
    public String deleteLostItem(
            @PathVariable Long id,
            Authentication authentication) {

        String email = authentication.getName();

        lostItemService.deleteLostItem(id, email);

        return "Lost item deleted successfully!";
    }


    @GetMapping("/search")
    public List<LostItem> searchLostItems(@RequestParam String itemName) {
        return lostItemService.searchLostItems(itemName);
    }

    @GetMapping("/category")
    public List<LostItem> getItemsByCategory(@RequestParam String category) {
        return lostItemService.getItemsByCategory(category);
    }

    @GetMapping("/location")
    public List<LostItem> getItemsByLocation(@RequestParam String location) {
        return lostItemService.getItemsByLocation(location);
    }

    @GetMapping("/status")
    public List<LostItem> getItemsByStatus(@RequestParam String status) {
        return lostItemService.getItemsByStatus(status);
    }

    @GetMapping("/filter")
    public List<LostItem> filterLostItems(
            @RequestParam(required = false) String itemName,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String status) {

        return lostItemService.filterLostItems(
                itemName, category, location, status
        );
    }

    @PatchMapping("/{id}/tracking-status")
    public LostItem updateTrackingStatus(
            @PathVariable Long id,
            @RequestParam String status,
            Authentication authentication) {

        return lostItemService.updateTrackingStatus(
                id,
                status,
                authentication.getName()
        );
    }

}
