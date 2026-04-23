package com.campus.share.dto;

import com.campus.share.entity.UserRole;
import com.campus.share.entity.UserVerificationStatus;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminUserResponse {

    private Long userId;
    private String phoneNumber;
    private String studentNo;
    private String fullName;
    private UserRole role;
    private boolean enabled;
    private Integer reputationScore;
    private UserVerificationStatus verificationStatus;
    private String verificationInfo;
    private String verificationRejectReason;
    private LocalDateTime verificationSubmittedAt;
    private LocalDateTime verificationReviewedAt;
    private LocalDateTime registeredAt;
}
