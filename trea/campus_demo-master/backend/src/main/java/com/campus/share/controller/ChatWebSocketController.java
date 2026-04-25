package com.campus.share.controller;

import com.campus.share.dto.ChatMessageResponse;
import com.campus.share.dto.ChatSendRequest;
import com.campus.share.security.CustomUserDetails;
import com.campus.share.service.ChatService;
import jakarta.validation.Valid;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")
    public void send(@Payload @Valid ChatSendRequest request, Principal principal) {
        Long senderUserId = extractUserId(principal);
        ChatMessageResponse saved = chatService.sendMessage(senderUserId, request);

        String recipientUser = String.valueOf(saved.getRecipientUserId());
        String senderUser = String.valueOf(saved.getSenderUserId());

        messagingTemplate.convertAndSendToUser(recipientUser, "/queue/messages", saved);
        messagingTemplate.convertAndSendToUser(senderUser, "/queue/messages", saved);

        // Fallback channel: some deployments may have user-destination mapping issues.
        messagingTemplate.convertAndSend("/topic/messages/" + recipientUser, saved);
        messagingTemplate.convertAndSend("/topic/messages/" + senderUser, saved);
    }

    private Long extractUserId(Principal principal) {
        if (!(principal instanceof org.springframework.security.core.Authentication auth)
                || !(auth.getPrincipal() instanceof CustomUserDetails details)) {
            throw new IllegalArgumentException("Unauthorized websocket principal");
        }
        return details.getUserId();
    }
}
