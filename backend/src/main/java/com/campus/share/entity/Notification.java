package com.campus.share.entity;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Notification {

    private Long notificationId;
    private Long recipientUserId;
    private String title;
    private String content;
    private boolean read;
    private Long relatedItemId;
    private Long relatedClaimId;
    private LocalDateTime createdAt;

    private User recipient;
}
