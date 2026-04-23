package com.campus.share.service;

import com.campus.share.dto.ItemMessageCreateRequest;
import com.campus.share.dto.ItemMessageResponse;
import com.campus.share.entity.Item;
import com.campus.share.entity.ItemApprovalStatus;
import com.campus.share.entity.ItemMessage;
import com.campus.share.entity.User;
import com.campus.share.exception.ApiException;
import com.campus.share.mapper.ItemMessageMapper;
import com.campus.share.mapper.ItemMapper;
import com.campus.share.mapper.UserMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ItemMessageService {

    private final ItemMessageMapper itemMessageMapper;
    private final ItemMapper itemMapper;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public List<ItemMessageResponse> listByItem(Long itemId) {
        Item item = itemMapper.findById(itemId);
        if (item == null) {
            throw new ApiException("Item not found");
        }
        if (item.getApprovalStatus() != ItemApprovalStatus.APPROVED) {
            throw new ApiException("Item is pending approval");
        }
        return itemMessageMapper.findByItemItemIdOrderByCreatedAtAsc(itemId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ItemMessageResponse create(Long itemId, Long senderUserId, ItemMessageCreateRequest request) {
        Item item = itemMapper.findById(itemId);
        if (item == null) {
            throw new ApiException("Item not found");
        }
        if (item.getApprovalStatus() != ItemApprovalStatus.APPROVED) {
            throw new ApiException("Item is pending approval");
        }
        User sender = userMapper.findById(senderUserId);
        if (sender == null) {
            throw new ApiException("User not found");
        }

        ItemMessage message = new ItemMessage();
        message.setItemId(itemId);
        message.setItem(item);
        message.setSenderUserId(senderUserId);
        message.setSender(sender);
        message.setMessageContent(request.getMessageContent().trim());

        itemMessageMapper.insert(message);
        return toResponse(message);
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
