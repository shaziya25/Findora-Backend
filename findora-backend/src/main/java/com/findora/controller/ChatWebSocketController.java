
package com.findora.controller;

import com.findora.dto.ChatMessageRequest;
import com.findora.dto.ChatMessageResponse;
import com.findora.service.ChatService;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

@Controller
public class ChatWebSocketController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatWebSocketController(
            ChatService chatService,
            SimpMessagingTemplate messagingTemplate) {
        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat/{conversationId}/send")
    public void sendMessage(
            @DestinationVariable Long conversationId,
            @Payload ChatMessageRequest request,
            Authentication authentication) {

        ChatMessageResponse savedMessage =
                chatService.saveMessage(
                        conversationId,
                        authentication.getName(),
                        request.content()
                );

        messagingTemplate.convertAndSend(
                "/topic/conversations/" + conversationId,
                savedMessage
        );
    }
}
