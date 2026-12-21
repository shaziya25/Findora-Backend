
package com.findora.repository;

import com.findora.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChatMessageRepository
        extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByConversation_IdOrderBySentAtAsc(
            Long conversationId
    );

    @Query("""
        SELECT COUNT(m)
        FROM ChatMessage m
        JOIN m.conversation c
        WHERE m.isRead = false
        AND m.sender.email <> :email
        AND (c.owner.email = :email OR c.interestedUser.email = :email)
    """)
    long countUnreadMessages(@Param("email") String email);

    @Modifying
    @Query("""
        UPDATE ChatMessage m
        SET m.isRead = true
        WHERE m.conversation.id = :conversationId
        AND m.sender.email <> :email
        AND m.isRead = false
    """)
    int markIncomingMessagesAsRead(
            @Param("conversationId") Long conversationId,
            @Param("email") String email
    );
}
