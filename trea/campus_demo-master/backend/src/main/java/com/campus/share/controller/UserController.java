package com.campus.share.controller;

import com.campus.share.dto.UserProfileResponse;
import com.campus.share.dto.UserPasswordUpdateRequest;
import com.campus.share.dto.UserProfileUpdateRequest;
import com.campus.share.dto.UserRoleUpdateRequest;
import com.campus.share.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
    public UserProfileResponse getMyProfile() {
        return userService.getMyProfile();
    }

    @PutMapping("/me")
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
    public UserProfileResponse updateMyProfile(@Valid @RequestBody UserProfileUpdateRequest request) {
        return userService.updateMyProfile(request);
    }

    @PutMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
    public void updateMyPassword(@Valid @RequestBody UserPasswordUpdateRequest request) {
        userService.updateMyPassword(request);
    }

    @PutMapping("/{userId}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public UserProfileResponse updateUserRole(
            @PathVariable Long userId,
            @Valid @RequestBody UserRoleUpdateRequest request) {
        return userService.updateUserRole(userId, request.getRole());
    }
}
