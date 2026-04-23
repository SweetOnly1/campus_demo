package com.campus.share.dto;

import com.campus.share.entity.UserRole;
import com.campus.share.entity.UserVerificationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthResponse {

    private String accessToken;
    private String tokenType;
    private long expiresIn;
    private Long userId;
    private String phoneNumber;
    private String studentNo;
    private String fullName;
    private UserRole role;
    private UserVerificationStatus verificationStatus;
}
