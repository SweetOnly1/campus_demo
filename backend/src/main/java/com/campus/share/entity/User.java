package com.campus.share.entity;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class User {

    private Long userId;
    private String loginAccount;
    private String phoneNumber;
    private String studentNo;
    private String fullName;
    private UserRole userRole;
    private boolean enabled = true;
    private UserVerificationStatus verificationStatus = UserVerificationStatus.PENDING;
    private String verificationInfo;
    private String verificationRejectReason;
    private LocalDateTime verificationSubmittedAt;
    private LocalDateTime verificationReviewedAt;
    private Integer reputationScore = 100;
    private String passwordHash;
    private LocalDateTime registeredAt;
    private LocalDateTime updatedAt;
}
