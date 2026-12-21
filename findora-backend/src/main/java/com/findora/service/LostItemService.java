
package com.findora.service;

import com.findora.entity.AppUser;
import com.findora.entity.LostItem;
import com.findora.exception.ResourceNotFoundException;
import com.findora.repository.AppUserRepository;
import com.findora.repository.LostItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import java.util.List;

@Service
public class LostItemService {

    private final LostItemRepository lostItemRepository;
    private final AppUserRepository appUserRepository;

    public LostItemService(
            LostItemRepository lostItemRepository,
            AppUserRepository appUserRepository) {
        this.lostItemRepository = lostItemRepository;
        this.appUserRepository = appUserRepository;
    }

    // Add item and automatically assign its owner
    public LostItem addLostItem(LostItem lostItem, String email) {

        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        lostItem.setUser(user);

        return lostItemRepository.save(lostItem);
    }

    // Get all lost items
    public List<LostItem> getAllLostItems() {
        return lostItemRepository.findAll();
    }

    // Get items posted by a particular user
    public List<LostItem> getMyItems(String email) {
        return lostItemRepository.findByUser_Email(email);
    }

    public LostItem updateLostItem(Long id, LostItem updatedItem, String email) {

        LostItem existingItem = lostItemRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Lost item not found"));

        // Verify ownership
        if (existingItem.getUser() == null ||
                !existingItem.getUser().getEmail().equals(email)) {
            throw new AccessDeniedException("You cannot edit this item");
        }

        existingItem.setItemName(updatedItem.getItemName());
        existingItem.setDescription(updatedItem.getDescription());
        existingItem.setCategory(updatedItem.getCategory());
        existingItem.setLocation(updatedItem.getLocation());
        existingItem.setDateLost(updatedItem.getDateLost());
        existingItem.setStatus(updatedItem.getStatus());

        return lostItemRepository.save(existingItem);
    }


    public void deleteLostItem(Long id, String email) {

        LostItem existingItem = lostItemRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Lost item not found with id: " + id));

        // Verify ownership
        if (existingItem.getUser() == null ||
                !existingItem.getUser().getEmail().equals(email)) {
            throw new AccessDeniedException("You cannot delete this item");
        }

        lostItemRepository.delete(existingItem);
    }

    public List<LostItem> searchLostItems(String itemName) {
        return lostItemRepository.findByItemNameContainingIgnoreCase(itemName);
    }

    public List<LostItem> getItemsByCategory(String category) {
        return lostItemRepository.findByCategoryIgnoreCase(category);
    }

    public List<LostItem> getItemsByLocation(String location) {
        return lostItemRepository.findByLocationContainingIgnoreCase(location);
    }

    public List<LostItem> getItemsByStatus(String status) {
        return lostItemRepository.findByStatusIgnoreCase(status);
    }

    public List<LostItem> filterLostItems(
            String itemName,
            String category,
            String location,
            String status) {

        return lostItemRepository.filterLostItems(
                itemName, category, location, status
        );
    }


    public LostItem updateTrackingStatus(
            Long id, String status, String email) {

        LostItem item = lostItemRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Item not found"));

        // Check item ownership
        if (item.getUser() == null ||
                !item.getUser().getEmail().equals(email)) {
            throw new AccessDeniedException(
                    "You cannot update this item's status");
        }

        // Validate allowed statuses
        List<String> allowedStatuses = List.of(
                "ACTIVE",
                "REPORTED_TO_POLICE",
                "HANDED_OVER",
                "RETURNED"
        );

        if (!allowedStatuses.contains(status)) {
            throw new IllegalArgumentException("Invalid tracking status");
        }

        item.setTrackingStatus(status);

        return lostItemRepository.save(item);
    }


    // ADMIN: Get all items
    public List<LostItem> getAllItemsForAdmin() {
        return lostItemRepository.findAll();
    }

    // ADMIN: Update tracking status of any item
    public LostItem updateTrackingStatusForAdmin(Long id, String status) {

        LostItem item = lostItemRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Item not found with id: " + id));

        List<String> allowedStatuses = List.of(
                "ACTIVE",
                "REPORTED_TO_POLICE",
                "HANDED_OVER",
                "RETURNED"
        );

        if (status == null || !allowedStatuses.contains(status)) {
            throw new IllegalArgumentException("Invalid tracking status");
        }

        item.setTrackingStatus(status);

        return lostItemRepository.save(item);
    }

    // ADMIN: Delete any item
    public void deleteItemForAdmin(Long id) {

        LostItem item = lostItemRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Item not found with id: " + id));

        lostItemRepository.delete(item);
    }


}
