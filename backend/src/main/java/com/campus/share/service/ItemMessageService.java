package com.campus.share.service;

import com.campus.share.dto.ItemMessageCreateRequest;
import com.campus.share.dto.ItemMessageResponse;
import com.campus.share.entity.Item;
import com.campus.share.entity.ItemApprovalStatus;
import com.campus.share.entity.ItemMessage;
import com.campus.share.entity.User;
import com.campus.share.exception.ApiException;
import com.campus.share.repository.ItemMessageRepository;
import com.campus.share.repository.ItemRepository;
import com.campus.share.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ItemMessageService {

    private final ItemMessageRepository itemMessageRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ItemMessageResponse> listByItem(Long itemId) {
        Item item = itemRepository.findById(itemId).orElseThrow(() -> new ApiException("Item not found"));
        if (item.getApprovalStatus() != ItemApprovalStatus.APPROVED) {
            throw new ApiException("Item is pending approval");
        }
        return itemMessageRepository.findByItemItemIdOrderByCreatedAtAsc(itemId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ItemMessageResponse create(Long itemId, Long senderUserId, ItemMessageCreateRequest request) {
        Item item = itemRepository.findById(itemId).orElseThrow(() -> new ApiException("Item not found"));
        if (item.getApprovalStatus() != ItemApprovalStatus.APPROVED) {
            throw new ApiException("Item is pending approval");
        }
        User sender = userRepository.findById(senderUserId)
                .orElseThrow(() -> new ApiException("User not found"));

        ItemMessage message = new ItemMessage();
        message.setItem(item);
        message.setSender(sender);
        message.setMessageContent(request.getMessageContent().trim());

        ItemMessage saved = itemMessageRepository.save(message);
        return toResponse(saved);
    }

    private ItemMessageResponse toResponse(ItemMessage message) {
        return ItemMessageResponse.builder()
                .messageId(message.getMessageId())
                .itemId(message.getItem().getItemId())
                .senderUserId(message.getSender().getUserId())
                .senderName(message.getSender().getFullName())
                .messageContent(message.getMessageContent())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
