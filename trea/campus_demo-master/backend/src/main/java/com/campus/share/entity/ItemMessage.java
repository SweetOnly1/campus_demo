package com.campus.share.entity;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ItemMessage {

    private Long messageId;
    private Long itemId;
    private Long senderUserId;
    private String messageContent;
    private LocalDateTime createdAt;

    private Item item;
    private User sender;
}
