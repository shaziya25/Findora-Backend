
package com.findora.repository;

import com.findora.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ConversationRepository
        extends JpaRepository<Conversation, Long> {

    Optional<Conversation> findByItem_IdAndInterestedUser_Email(
            Long itemId, String email
    );

    List<Conversation> findByOwner_EmailOrInterestedUser_EmailOrderByCreatedAtDesc(
            String ownerEmail, String interestedEmail
    );
}
