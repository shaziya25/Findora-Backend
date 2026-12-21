
package com.findora.config;

import com.findora.service.ChatService;
import com.findora.service.CustomUserDetailsService;
import com.findora.service.JwtService;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class ChatAuthChannelInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final ChatService chatService;

    public ChatAuthChannelInterceptor(
            JwtService jwtService,
            CustomUserDetailsService userDetailsService,
            ChatService chatService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.chatService = chatService;
    }

    @Override
    public Message<?> preSend(
            Message<?> message, MessageChannel channel) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(
                        message, StompHeaderAccessor.class);

        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        StompCommand command = accessor.getCommand();

        if (command == StompCommand.CONNECT) {

            String authHeader =
                    accessor.getFirstNativeHeader("Authorization");

            if (authHeader == null ||
                    !authHeader.startsWith("Bearer ")) {
                throw new IllegalArgumentException(
                        "Missing WebSocket authentication token");
            }

            String token = authHeader.substring(7);
            String email = jwtService.extractEmail(token);

            if (!jwtService.isTokenValid(token, email)) {
                throw new IllegalArgumentException("Invalid token");
            }

            UserDetails userDetails =
                    userDetailsService.loadUserByUsername(email);

            var authentication =
                    new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

            accessor.setUser(authentication);
        }

        if (command == StompCommand.SUBSCRIBE ||
                command == StompCommand.SEND) {

            if (!(accessor.getUser()
                    instanceof org.springframework.security.core.Authentication auth)) {
                throw new IllegalArgumentException(
                        "Unauthenticated WebSocket request");
            }

            String destination = accessor.getDestination();

            Pattern subscribePattern =
                    Pattern.compile("/topic/conversations/(\\d+)");

            Pattern sendPattern =
                    Pattern.compile("/app/chat/(\\d+)/send");

            Matcher matcher = null;

            if (command == StompCommand.SUBSCRIBE) {
                matcher = subscribePattern.matcher(
                        destination == null ? "" : destination);
            } else {
                matcher = sendPattern.matcher(
                        destination == null ? "" : destination);
            }

            if (!matcher.matches()) {
                throw new IllegalArgumentException(
                        "Invalid chat destination");
            }

            Long conversationId = Long.parseLong(matcher.group(1));

            chatService.assertParticipant(
                    conversationId, auth.getName());
        }

        return message;
    }
}
