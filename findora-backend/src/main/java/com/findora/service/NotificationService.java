
package com.findora.service;

import com.findora.dto.NotificationResponse;
import com.findora.entity.*;
import com.findora.repository.NotificationRepository;
import com.findora.repository.AppUserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final AppUserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            AppUserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void createChatNotification(
            AppUser recipient,
            AppUser sender,
            Conversation conversation) {

        Notification notification = new Notification();

        notification.setRecipient(recipient);
        notification.setTitle("New message");
        notification.setMessage(
                sender.getFullName() + " sent you a message about "
                        + conversation.getItem().getItemName()
        );
        notification.setType("CHAT");
        notification.setRelatedItemId(conversation.getItem().getId());
        notification.setRelatedConversationId(conversation.getId());
        notification.setRead(false);

        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications(String email) {

        return notificationRepository
                .findByRecipient_EmailOrderByCreatedAtDesc(email)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(String email) {

        return notificationRepository
                .countByRecipient_EmailAndIsReadFalse(email);
    }

    @Transactional
    public void markAsRead(Long id, String email) {

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        if (!notification.getRecipient().getEmail().equals(email)) {
            throw new AccessDeniedException(
                    "You cannot access this notification"
            );
        }

        notification.setRead(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(String email) {

        List<Notification> notifications =
                notificationRepository
                        .findByRecipient_EmailAndIsReadFalseOrderByCreatedAtDesc(
                                email
                        );

        notifications.forEach(notification ->
                notification.setRead(true));

        notificationRepository.saveAll(notifications);
    }

    private NotificationResponse toResponse(Notification notification) {

        return new NotificationResponse(
                notification.getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.getRelatedItemId(),
                notification.getRelatedConversationId(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}
