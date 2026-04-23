package com.campus.share.dto;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChatMessageResponse {

    private Long chatMessageId;
    private Long itemId;
    private Long senderUserId;
    private String senderName;
    private Long recipientUserId;
    private String recipientName;
    private String messageContent;
    private LocalDateTime createdAt;
}
