package com.campus.share.service;

import com.campus.share.dto.ChatMessageResponse;
import com.campus.share.dto.ChatConversationResponse;
import com.campus.share.dto.ChatSendRequest;
import com.campus.share.entity.ChatMessage;
import com.campus.share.entity.Item;
import com.campus.share.entity.User;
import com.campus.share.exception.ApiException;
import com.campus.share.mapper.ChatMessageMapper;
import com.campus.share.mapper.ItemMapper;
import com.campus.share.mapper.UserMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageMapper chatMessageMapper;
    private final UserMapper userMapper;
    private final ItemMapper itemMapper;

    @Transactional
    public ChatMessageResponse sendMessage(Long senderUserId, ChatSendRequest request) {
        User sender = userMapper.findById(senderUserId);
        if (sender == null) {
            throw new ApiException("Sender not found");
        }
        User recipient = userMapper.findById(request.getRecipientUserId());
        if (recipient == null) {
            throw new ApiException("Recipient not found");
        }
        if (sender.getUserId().equals(recipient.getUserId())) {
            throw new ApiException("Cannot send message to yourself");
        }

        Item item = null;
        if (request.getItemId() != null) {
            item = itemMapper.findById(request.getItemId());
            if (item == null) {
                throw new ApiException("Item not found");
            }
        }

        ChatMessage message = new ChatMessage();
        message.setItemId(request.getItemId());
        message.setItem(item);
        message.setSenderUserId(senderUserId);
        message.setSender(sender);
        message.setRecipientUserId(request.getRecipientUserId());
        message.setRecipient(recipient);
        message.setMessageContent(request.getMessageContent().trim());

        chatMessageMapper.insert(message);
        return toResponse(message);
    }

    @Transactional(readOnly = true)
    public List<ChatMessageResponse> history(Long currentUserId, Long peerUserId, Long itemId) {
        if (!userMapper.existsById(currentUserId) || !userMapper.existsById(peerUserId)) {
            throw new ApiException("User not found");
        }
        return chatMessageMapper.findHistory(currentUserId, peerUserId, itemId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ChatConversationResponse> conversations(Long currentUserId, int limit) {
        if (!userMapper.existsById(currentUserId)) {
            throw new ApiException("User not found");
        }

        int safeLimit = Math.min(Math.max(limit, 1), 100);
        List<ChatMessage> recent = chatMessageMapper.findRecentForUser(currentUserId, 500);

        Map<String, ChatConversationResponse> map = new HashMap<>();
        for (ChatMessage message : recent) {
            Long peerUserId = message.getSender().getUserId().equals(currentUserId)
                    ? message.getRecipient().getUserId()
                    : message.getSender().getUserId();
            String peerName = message.getSender().getUserId().equals(currentUserId)
                    ? message.getRecipient().getFullName()
                    : message.getSender().getFullName();

            Long msgItemId = message.getItem() == null ? null : message.getItem().getItemId();
            String key = peerUserId + ":" + (msgItemId == null ? 0 : msgItemId);
            if (map.containsKey(key)) {
                continue;
            }

            String itemLabel = msgItemId == null
                    ? "私聊"
                    : "物品：" + message.getItem().getItemName();

            map.put(key, ChatConversationResponse.builder()
                    .key(key)
                    .peerUserId(peerUserId)
                    .peerName(peerName)
                    .itemId(msgItemId)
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
