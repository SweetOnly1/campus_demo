package com.campus.share.dto;

import com.campus.share.entity.UserRole;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserProfileResponse {

    private Long userId;
    private String phoneNumber;
    private String studentNo;
    private String fullName;
    private UserRole role;
    private boolean enabled;
    private Integer reputationScore;
    private LocalDateTime registeredAt;
}
