package com.campus.share.service;

import com.campus.share.dto.ChatMessageResponse;
import com.campus.share.dto.ChatConversationResponse;
import com.campus.share.dto.ChatSendRequest;
import com.campus.share.entity.ChatMessage;
import com.campus.share.entity.Item;
import com.campus.share.entity.User;
import com.campus.share.exception.ApiException;
import com.campus.share.repository.ChatMessageRepository;
import com.campus.share.repository.ItemRepository;
import com.campus.share.repository.UserRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;

    @Transactional
    public ChatMessageResponse sendMessage(Long senderUserId, ChatSendRequest request) {
        User sender = userRepository.findById(senderUserId)
                .orElseThrow(() -> new ApiException("Sender not found"));
        User recipient = userRepository.findById(request.getRecipientUserId())
                .orElseThrow(() -> new ApiException("Recipient not found"));
        if (sender.getUserId().equals(recipient.getUserId())) {
            throw new ApiException("Cannot send message to yourself");
        }

        Item item = null;
        if (request.getItemId() != null) {
            item = itemRepository.findById(request.getItemId())
                    .orElseThrow(() -> new ApiException("Item not found"));
        }

        ChatMessage message = new ChatMessage();
        message.setItem(item);
        message.setSender(sender);
        message.setRecipient(recipient);
        message.setMessageContent(request.getMessageContent().trim());

        ChatMessage saved = chatMessageRepository.save(message);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ChatMessageResponse> history(Long currentUserId, Long peerUserId, Long itemId) {
        if (!userRepository.existsById(currentUserId) || !userRepository.existsById(peerUserId)) {
            throw new ApiException("User not found");
        }
        return chatMessageRepository.findHistory(currentUserId, peerUserId, itemId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ChatConversationResponse> conversations(Long currentUserId, int limit) {
        if (!userRepository.existsById(currentUserId)) {
            throw new ApiException("User not found");
        }

        int safeLimit = Math.min(Math.max(limit, 1), 100);
        List<ChatMessage> recent = chatMessageRepository.findRecentForUser(currentUserId, PageRequest.of(0, 500));

        Map<String, ChatConversationResponse> map = new HashMap<>();
        for (ChatMessage message : recent) {
            Long peerUserId = message.getSender().getUserId().equals(currentUserId)
                    ? message.getRecipient().getUserId()
                    : message.getSender().getUserId();
            String peerName = message.getSender().getUserId().equals(currentUserId)
                    ? message.getRecipient().getFullName()
                    : message.getSender().getFullName();

            Long itemId = message.getItem() == null ? null : message.getItem().getItemId();
            String key = peerUserId + ":" + (itemId == null ? 0 : itemId);
            if (map.containsKey(key)) {
                continue;
            }

            String itemLabel = itemId == null
                    ? "私聊"
                    : "物品：" + message.getItem().getItemName();

            map.put(key, ChatConversationResponse.builder()
                    .key(key)
                    .peerUserId(peerUserId)
                    .peerName(peerName)
                    .itemId(itemId)
                    .itemLabel(itemLabel)
                    .lastMessage(message.getMessageContent())
                    .lastMessageAt(message.getCreatedAt())
                    .build());
        }

        List<ChatConversationResponse> result = new ArrayList<>(map.values());
        result.sort((a, b) -> b.getLastMessageAt().compareTo(a.getLastMessageAt()));
        if (result.size() > safeLimit) {
            return result.subList(0, safeLimit);
        }
        return result;
    }

    private ChatMessageResponse toResponse(ChatMessage message) {
        return ChatMessageResponse.builder()
                .chatMessageId(message.getChatMessageId())
                .itemId(message.getItem() == null ? null : message.getItem().getItemId())
                .senderUserId(message.getSender().getUserId())
                .senderName(message.getSender().getFullName())
                .recipientUserId(message.getRecipient().getUserId())
                .recipientName(message.getRecipient().getFullName())
                .messageContent(message.getMessageContent())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
