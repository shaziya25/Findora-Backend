
package com.findora.repository;

import com.findora.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipient_EmailOrderByCreatedAtDesc(
            String email
    );

    long countByRecipient_EmailAndIsReadFalse(String email);

    List<Notification> findByRecipient_EmailAndIsReadFalseOrderByCreatedAtDesc(
            String email
    );

    Optional<Notification> findByIdAndRecipient_Email(
            Long id, String email
    );
}
