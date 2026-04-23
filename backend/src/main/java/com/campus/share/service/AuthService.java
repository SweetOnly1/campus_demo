package com.campus.share.service;

import com.campus.share.dto.AuthLoginRequest;
import com.campus.share.dto.AuthRegisterRequest;
import com.campus.share.dto.AuthResponse;
import com.campus.share.entity.User;
import com.campus.share.entity.UserRole;
import com.campus.share.entity.UserVerificationStatus;
import com.campus.share.exception.ApiException;
import com.campus.share.repository.UserRepository;
import com.campus.share.security.CustomUserDetails;
import com.campus.share.security.JwtService;
import io.jsonwebtoken.JwtException;
import java.time.LocalDateTime;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RevokedTokenService revokedTokenService;

    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    @Transactional
    public AuthResponse register(AuthRegisterRequest request) {
        String phoneNumber = normalize(request.getPhoneNumber());
        String studentNo = normalize(request.getStudentNo());
        if (phoneNumber == null && studentNo == null) {
            throw new ApiException("Phone number or student number is required");
        }
        if (phoneNumber != null && !PHONE_PATTERN.matcher(phoneNumber).matches()) {
            throw new ApiException("Invalid phone number format");
        }
        if (phoneNumber != null && userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new ApiException("Phone number already exists");
        }
        if (studentNo != null && userRepository.existsByStudentNo(studentNo)) {
            throw new ApiException("Student number already exists");
        }

        UserRole registerRole = resolveRegisterRole(request.getRole());

        User user = new User();
        user.setPhoneNumber(phoneNumber);
        user.setStudentNo(studentNo);
        user.setFullName(request.getFullName().trim());
        user.setUserRole(registerRole);
        user.setEnabled(true);
        user.setVerificationStatus(UserVerificationStatus.PENDING);
        user.setVerificationInfo(request.getVerificationInfo().trim());
        user.setVerificationRejectReason(null);
        user.setVerificationSubmittedAt(LocalDateTime.now());
        user.setVerificationReviewedAt(null);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        User saved = userRepository.save(user);

        return buildAuthResponse(saved);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(AuthLoginRequest request) {
        String account = request.getAccount().trim();
        User user = userRepository.findByStudentNoOrPhoneNumber(account)
                .orElseThrow(() -> new ApiException("账号不存在"));

        if (!user.isEnabled()) {
            throw new ApiException("账号已被禁用");
        }
        if (user.getVerificationStatus() == UserVerificationStatus.PENDING) {
            throw new ApiException("账号待管理员审核，请稍后再试");
        }
        if (user.getVerificationStatus() == UserVerificationStatus.REJECTED) {
            throw new ApiException("账号审核未通过，请联系管理员");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new ApiException("密码错误");
        }
        return buildAuthResponse(user);
    }

    @Transactional
    public void logout(String bearerToken, Long fallbackUserId) {
        if (bearerToken == null || !bearerToken.startsWith("Bearer ")) {
            throw new ApiException("Authorization token is required");
        }
        String token = bearerToken.substring(7);
        try {
            Long userId = Long.parseLong(jwtService.extractUserId(token));
            revokedTokenService.revoke(token, userId);
            return;
        } catch (JwtException | IllegalArgumentException ignored) {
            if (fallbackUserId != null) {
                revokedTokenService.revoke(token, fallbackUserId);
                return;
            }
            throw new ApiException("Invalid token");
        }
    }

    private AuthResponse buildAuthResponse(User user) {
        CustomUserDetails userDetails = new CustomUserDetails(user);
        String token = jwtService.generateToken(userDetails);
        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getJwtExpirationSeconds(),
                user.getUserId(),
                user.getPhoneNumber(),
                user.getStudentNo(),
                user.getFullName(),
                user.getUserRole(),
                user.getVerificationStatus()
        );
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private UserRole resolveRegisterRole(UserRole role) {
        if (role == null) {
            return UserRole.STUDENT;
        }
        if (role == UserRole.ADMIN) {
            throw new ApiException("Register role ADMIN is not allowed");
        }
        return role;
    }
}
