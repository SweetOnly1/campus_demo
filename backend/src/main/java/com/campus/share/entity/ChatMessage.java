package com.campus.share.entity;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatMessage {

    private Long chatMessageId;
    private Long itemId;
    private Long senderUserId;
    private Long recipientUserId;
    private String messageContent;
    private LocalDateTime createdAt;

    private Item item;
    private User sender;
    private User recipient;
}
