package com.campus.share.entity;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Report {

    private Long reportId;
    private Long reporterUserId;
    private Long reportedUserId;
    private Long reportedItemId;
    private String reportReason;
    private ReportStatus reportStatus;
    private String resolutionNote;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;

    private User reporter;
    private User reportedUser;
    private Item reportedItem;
}
