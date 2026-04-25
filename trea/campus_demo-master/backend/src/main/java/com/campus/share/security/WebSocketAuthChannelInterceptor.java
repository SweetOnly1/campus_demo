package com.campus.share.security;

import com.campus.share.service.RevokedTokenService;
import io.jsonwebtoken.JwtException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WebSocketAuthChannelInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;
    private final CustomUserDetailsService customUserDetailsService;
    private final RevokedTokenService revokedTokenService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null) {
            return message;
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String bearer = resolveAuthorizationHeader(accessor);
            if (bearer == null || !bearer.startsWith("Bearer ")) {
                throw new IllegalArgumentException("Missing authorization token");
            }
            String token = bearer.substring(7);
            String tokenJti = jwtService.extractJti(token);
            if (revokedTokenService.isRevoked(tokenJti)) {
                throw new IllegalArgumentException("Token revoked");
            }

            try {
                String userId = jwtService.extractUserId(token);
                CustomUserDetails userDetails = (CustomUserDetails) customUserDetailsService.loadUserByUsername(userId);
                if (!userDetails.isEnabled()) {
                    throw new IllegalArgumentException("Account disabled");
                }
                if (!jwtService.isTokenValid(token, userDetails)) {
                    throw new IllegalArgumentException("Invalid token");
                }
                Authentication authentication = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                accessor.setUser(authentication);
            } catch (JwtException ex) {
                throw new IllegalArgumentException("Invalid token");
            }
        }

        if (StompCommand.SEND.equals(accessor.getCommand()) && accessor.getUser() == null) {
            throw new IllegalArgumentException("Unauthenticated websocket request");
        }
        return message;
    }

    private String resolveAuthorizationHeader(StompHeaderAccessor accessor) {
        List<String> values = accessor.getNativeHeader("Authorization");
        if (values == null || values.isEmpty()) {
            return null;
        }
        return values.get(0);
    }
}
