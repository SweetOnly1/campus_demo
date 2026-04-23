package com.campus.share.dto;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChatConversationResponse {

    private String key;
    private Long peerUserId;
    private String peerName;
    private Long itemId;
    private String itemLabel;
    private String lastMessage;
    private LocalDateTime lastMessageAt;
}
