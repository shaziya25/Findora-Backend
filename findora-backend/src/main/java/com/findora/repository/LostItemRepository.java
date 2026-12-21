
package com.findora.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.findora.entity.LostItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import com.findora.entity.LostItem;
import java.util.List;


@Repository
public interface LostItemRepository extends JpaRepository<LostItem, Long> {

    List<LostItem> findByItemNameContainingIgnoreCase(String itemName);
    List<LostItem> findByCategoryIgnoreCase(String category);
    List<LostItem> findByLocationContainingIgnoreCase(String location);
    List<LostItem> findByStatusIgnoreCase(String status);
    List<LostItem> findByUser_Email(String email);
    long countByStatusIgnoreCase(String status);

    long countByTrackingStatusIgnoreCase(String trackingStatus);


    @Query("SELECT l FROM LostItem l WHERE " +
            "(:itemName IS NULL OR LOWER(l.itemName) LIKE LOWER(CONCAT('%', :itemName, '%'))) AND " +
            "(:category IS NULL OR LOWER(l.category) = LOWER(:category)) AND " +
            "(:location IS NULL OR LOWER(l.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
            "(:status IS NULL OR LOWER(l.status) = LOWER(:status))")
    List<LostItem> filterLostItems(
            @Param("itemName") String itemName,
            @Param("category") String category,
            @Param("location") String location,
            @Param("status") String status
    );

}
