package com.campus.share.dto;

import com.campus.share.entity.ActivityDonationStatus;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ActivityDonationResponse {

    private Long donationId;
    private Long activityId;
    private Long studentUserId;
    private String studentName;
    private String donationItemName;
    private String donationDescription;
    private String contactInfo;
    private ActivityDonationStatus donationStatus;
    private LocalDateTime submittedAt;
    private LocalDateTime updatedAt;
}
