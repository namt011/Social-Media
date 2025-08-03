package com.example.Web_Social.Security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
public class WebSocketAuthInterceptor implements ChannelInterceptor {
    private final JwtTokenProvider jwtTokenProvider;
    private static final Logger logger = LoggerFactory.getLogger(WebSocketAuthInterceptor.class);

    public WebSocketAuthInterceptor(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null) {
            System.out.println("WebSocket Command: " + accessor.getCommand());
            System.out.println("Headers: " + accessor.toNativeHeaderMap());
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String token = accessor.getFirstNativeHeader("Authorization");
            logger.debug("WebSocket CONNECT request with token: {}", token);

            if (token == null || !token.startsWith("Bearer ")) {
                logger.error("Missing or invalid Authorization header");
                throw new AccessDeniedException("Missing or invalid authorization token");
            }

            token = token.substring(7);
            try {
                if (!jwtTokenProvider.validateToken(token)) {
                    logger.error("Invalid JWT token");
                    throw new AccessDeniedException("Invalid token");
                }
                String userId = String.valueOf(jwtTokenProvider.getUserIdFromJWT(token));
                accessor.getSessionAttributes().put("userId", userId);
                logger.info("Authenticated user {} for WebSocket", userId);
            } catch (Exception e) {
                logger.error("Authentication error: {}", e.getMessage());
                throw new AccessDeniedException("Authentication failed");
            }
        }
        return message;
    }
}