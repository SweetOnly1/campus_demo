package com.campus.share.controller;

import com.campus.share.dto.ChatMessageResponse;
import com.campus.share.dto.ChatConversationResponse;
import com.campus.share.security.AuthContext;
import com.campus.share.service.ChatService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chats")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping("/history")
    public List<ChatMessageResponse> history(
            @RequestParam Long peerUserId,
            @RequestParam(required = false) Long itemId,
            Authentication authentication) {
        return chatService.history(AuthContext.currentUserId(authentication), peerUserId, itemId);
    }

    @GetMapping("/conversations")
    public List<ChatConversationResponse> conversations(
            @RequestParam(defaultValue = "30") int limit,
            Authentication authentication) {
        return chatService.conversations(AuthContext.currentUserId(authentication), limit);
    }
}
