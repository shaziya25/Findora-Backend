
package com.findora.controller;

import com.findora.dto.ChatMessageResponse;
import com.findora.dto.ConversationResponse;
import com.findora.service.ChatService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/conversations")
    public ConversationResponse startConversation(
            @RequestBody Map<String, Long> request,
            Authentication authentication) {

        return chatService.startConversation(
                request.get("itemId"),
                authentication.getName()
        );
    }

    @GetMapping("/conversations")
    public List<ConversationResponse> getMyConversations(
            Authentication authentication) {

        return chatService.getMyConversations(authentication.getName());
    }

    @GetMapping("/conversations/{id}/messages")
    public List<ChatMessageResponse> getMessages(
            @PathVariable Long id,
            Authentication authentication) {

        return chatService.getMessages(id, authentication.getName());
    }

    @GetMapping("/unread-count")
    public Map<String, Long> getUnreadCount(
            Authentication authentication) {

        return Map.of(
                "count",
                chatService.getUnreadCount(authentication.getName())
        );
    }
}
