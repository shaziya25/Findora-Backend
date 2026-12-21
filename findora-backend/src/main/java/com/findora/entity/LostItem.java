package com.findora.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.PrePersist;

@Entity
@Table(name = "lost_items")
public class LostItem {

    @Id
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Item name is required")
    @Size(max = 100, message = "Item name cannot exceed 100 characters")
    private String itemName;

    @NotBlank(message = "Description is required")
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    @NotBlank(message = "Category is required")
    private String category;


    @NotBlank(message = "Location is required")
    private String location;


    @NotNull(message = "Date lost is required")
    private LocalDate dateLost;

    @NotBlank(message = "Status is required")
    @Pattern(
            regexp = "^(LOST|FOUND)$",
            flags = Pattern.Flag.CASE_INSENSITIVE,
            message = "Status must be either LOST or FOUND"
    )
    private String status;


    private String imageUrl;
    @Column(nullable = false)
    private boolean valuableItem = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private AppUser user;

    @Pattern(
            regexp = "^(ACTIVE|REPORTED_TO_POLICE|HANDED_OVER|RETURNED)$",
            message = "Invalid tracking status"
    )
    private String trackingStatus = "ACTIVE";

    @PrePersist
    public void setDefaultTrackingStatus() {
        if (trackingStatus == null || trackingStatus.isBlank()) {
            trackingStatus = "ACTIVE";
        }
    }


    // Constructors
    public LostItem() {
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDate getDateLost() {
        return dateLost;
    }

    public void setDateLost(LocalDate dateLost) {
        this.dateLost = dateLost;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getImageUrl(){return imageUrl;}

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public AppUser getUser() {
        return user;
    }

    public void setUser(AppUser user) {
        this.user = user;
    }
    public String getTrackingStatus() {
        return trackingStatus;
    }

    public void setTrackingStatus(String trackingStatus) {
        this.trackingStatus = trackingStatus;
    }

    public boolean isValuableItem() {
        return valuableItem;
    }

    public void setValuableItem(boolean valuableItem) {
        this.valuableItem = valuableItem;
    }
}
