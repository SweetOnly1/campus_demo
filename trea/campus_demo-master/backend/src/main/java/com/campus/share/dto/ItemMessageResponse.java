package com.campus.share.dto;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ItemMessageResponse {

    private Long messageId;
    private Long itemId;
    private Long senderUserId;
    private String senderName;
    private String messageContent;
    private LocalDateTime createdAt;
}
