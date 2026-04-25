package com.campus.share.dto;

import com.campus.share.entity.ReportStatus;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReportResponse {

    private Long reportId;
    private Long reporterUserId;
    private String reporterName;
    private Long reportedUserId;
    private String reportedUserName;
    private Long reportedItemId;
    private String reportedItemName;
    private String reportReason;
    private ReportStatus reportStatus;
    private String resolutionNote;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;
}
