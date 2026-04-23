package com.campus.share.dto;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class NotificationResponse {

    private Long notificationId;
    private String title;
    private String content;
    private boolean read;
    private Long relatedItemId;
    private Long relatedClaimId;
    private LocalDateTime createdAt;
}
