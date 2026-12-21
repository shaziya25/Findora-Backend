
package com.findora.service;

import com.findora.dto.ChatMessageResponse;
import com.findora.dto.ConversationResponse;
import com.findora.entity.*;
import com.findora.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChatService {

    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;
    private final LostItemRepository lostItemRepository;
    private final AppUserRepository userRepository;
    private final NotificationService notificationService;

    public ChatService(
            ConversationRepository conversationRepository,
            ChatMessageRepository messageRepository,
            LostItemRepository lostItemRepository,
            AppUserRepository userRepository,
            NotificationService notificationService) {

        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.lostItemRepository = lostItemRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    // START OR GET EXISTING CONVERSATION
    @Transactional
    public ConversationResponse startConversation(
            Long itemId, String email) {

        LostItem item = lostItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        AppUser interestedUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        AppUser owner = item.getUser();

        if (owner == null) {
            throw new RuntimeException("This item has no registered owner");
        }

        if (owner.getId().equals(interestedUser.getId())) {
            throw new AccessDeniedException(
                    "You cannot start a conversation with yourself");
        }

        Conversation conversation = conversationRepository
                .findByItem_IdAndInterestedUser_Email(itemId, email)
                .orElseGet(() -> {
                    Conversation newConversation = new Conversation();
                    newConversation.setItem(item);
                    newConversation.setOwner(owner);
                    newConversation.setInterestedUser(interestedUser);
                    return conversationRepository.save(newConversation);
                });

        return toConversationResponse(conversation, email);
    }

    // GET ALL MY CONVERSATIONS
    @Transactional(readOnly = true)
    public List<ConversationResponse> getMyConversations(String email) {

        return conversationRepository
                .findByOwner_EmailOrInterestedUser_EmailOrderByCreatedAtDesc(
                        email, email)
                .stream()
                .map(c -> toConversationResponse(c, email))
                .toList();
    }

    // GET MESSAGES AND MARK INCOMING MESSAGES AS READ
    @Transactional
    public List<ChatMessageResponse> getMessages(
            Long conversationId, String email) {

        assertParticipant(conversationId, email);

        messageRepository.markIncomingMessagesAsRead(
                conversationId, email);

        return messageRepository
                .findByConversation_IdOrderBySentAtAsc(conversationId)
                .stream()
                .map(this::toMessageResponse)
                .toList();
    }

    // GET TOTAL UNREAD MESSAGE COUNT
    @Transactional(readOnly = true)
    public long getUnreadCount(String email) {
        return messageRepository.countUnreadMessages(email);
    }

    // SAVE MESSAGE AND NOTIFY OTHER PARTICIPANT
    @Transactional
    public ChatMessageResponse saveMessage(
            Long conversationId,
            String email,
            String content) {

        assertParticipant(conversationId, email);

        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Message cannot be empty");
        }

        if (content.length() > 2000) {
            throw new IllegalArgumentException(
                    "Message cannot exceed 2000 characters");
        }

        Conversation conversation = conversationRepository
                .findById(conversationId)
                .orElseThrow(() ->
                        new RuntimeException("Conversation not found"));

        AppUser sender = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ChatMessage message = new ChatMessage();
        message.setConversation(conversation);
        message.setSender(sender);
        message.setContent(content.trim());

        ChatMessage savedMessage = messageRepository.save(message);

        AppUser recipient =
                conversation.getOwner().getId().equals(sender.getId())
                        ? conversation.getInterestedUser()
                        : conversation.getOwner();

        notificationService.createChatNotification(
                recipient, sender, conversation);

        return toMessageResponse(savedMessage);
    }

    // CHECK WHETHER USER BELONGS TO CONVERSATION
    @Transactional(readOnly = true)
    public void assertParticipant(Long conversationId, String email) {

        Conversation conversation = conversationRepository
                .findById(conversationId)
                .orElseThrow(() ->
                        new RuntimeException("Conversation not found"));

        boolean isOwner =
                conversation.getOwner().getEmail().equals(email);

        boolean isInterestedUser =
                conversation.getInterestedUser().getEmail().equals(email);

        if (!isOwner && !isInterestedUser) {
            throw new AccessDeniedException(
                    "You are not a participant in this conversation");
        }
    }

    // CONVERT CONVERSATION TO DTO
    private ConversationResponse toConversationResponse(
            Conversation conversation, String currentEmail) {

        AppUser otherUser =
                conversation.getOwner().getEmail().equals(currentEmail)
                        ? conversation.getInterestedUser()
                        : conversation.getOwner();

        return new ConversationResponse(
                conversation.getId(),
                conversation.getItem().getId(),
                conversation.getItem().getItemName(),
                otherUser.getId(),
                otherUser.getFullName(),
                conversation.getCreatedAt()
        );
    }

    // CONVERT MESSAGE TO DTO
    private ChatMessageResponse toMessageResponse(ChatMessage message) {

        return new ChatMessageResponse(
                message.getId(),
                message.getSender().getId(),
                message.getSender().getFullName(),
                message.getContent(),
                message.getSentAt(),
                message.isRead()
        );
    }
}
