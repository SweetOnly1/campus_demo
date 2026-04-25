package com.campus.share.entity;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActivityDonation {

    private Long donationId;
    private Long activityId;
    private Long studentUserId;
    private String donationItemName;
    private String donationDescription;
    private String contactInfo;
    private ActivityDonationStatus donationStatus = ActivityDonationStatus.SUBMITTED;
    private LocalDateTime submittedAt;
    private LocalDateTime updatedAt;

    private Activity activity;
    private User student;
}
