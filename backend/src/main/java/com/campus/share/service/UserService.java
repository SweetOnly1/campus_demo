package com.campus.share.service;

import com.campus.share.config.AdminAccountProperties;
import com.campus.share.dto.UserProfileResponse;
import com.campus.share.dto.UserPasswordUpdateRequest;
import com.campus.share.dto.UserProfileUpdateRequest;
import com.campus.share.entity.User;
import com.campus.share.entity.UserRole;
import com.campus.share.exception.ApiException;
import com.campus.share.mapper.UserMapper;
import com.campus.share.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AdminAccountProperties adminAccountProperties;

    @Transactional(readOnly = true)
    public UserProfileResponse getMyProfile() {
        User user = getCurrentUser();
        return toProfileResponse(user);
    }

    @Transactional
    public UserProfileResponse updateMyProfile(UserProfileUpdateRequest request) {
        User user = getCurrentUser();
        user.setFullName(request.getFullName().trim());
        userMapper.update(user);
        return toProfileResponse(user);
    }

    @Transactional
    public void updateMyPassword(UserPasswordUpdateRequest request) {
        User user = getCurrentUser();
        if (isFixedAdmin(user)) {
            throw new ApiException("Fixed admin password cannot be changed");
        }
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new ApiException("Current password is incorrect");
        }
        if (request.getCurrentPassword().equals(request.getNewPassword())) {
            throw new ApiException("New password must be different from current password");
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new ApiException("Password confirmation does not match");
        }
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userMapper.update(user);
    }

    @Transactional
    public UserProfileResponse updateUserRole(Long userId, UserRole role) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new ApiException("User not found");
        }
        if (role == UserRole.ADMIN && !isFixedAdmin(user)) {
            throw new ApiException("Only fixed admin account can have ADMIN role");
        }
        if (isFixedAdmin(user) && role != UserRole.ADMIN) {
            throw new ApiException("Fixed admin role cannot be changed");
        }
        user.setUserRole(role);
        userMapper.update(user);
        return toProfileResponse(user);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails details)) {
            throw new ApiException("Authentication required");
        }
        User user = userMapper.findById(details.getUserId());
        if (user == null) {
            throw new ApiException("User not found");
        }
        return user;
    }

    private boolean isFixedAdmin(User user) {
        String fixedAccount = normalizeAccount(adminAccountProperties.getAccount());
        if (fixedAccount == null || user == null) {
            return false;
        }
        return fixedAccount.equals(normalizeAccount(user.getStudentNo()))
                || fixedAccount.equals(normalizeAccount(user.getPhoneNumber()))
                || fixedAccount.equals(normalizeAccount(user.getLoginAccount()));
    }

    private String normalizeAccount(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private UserProfileResponse toProfileResponse(User user) {
        return UserProfileResponse.builder()
                .userId(user.getUserId())
                .phoneNumber(user.getPhoneNumber())
                .studentNo(user.getStudentNo())
                .fullName(user.getFullName())
                .role(user.getUserRole())
                .enabled(user.isEnabled())
            .reputationScore(user.getReputationScore())
                .registeredAt(user.getRegisteredAt())
                .build();
    }
}
