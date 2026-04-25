package com.campus.share.controller;

import com.campus.share.dto.NotificationResponse;
import com.campus.share.security.AuthContext;
import com.campus.share.service.NotificationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/me")
    public List<NotificationResponse> myNotifications(Authentication authentication) {
        return notificationService.listMyNotifications(AuthContext.currentUserId(authentication));
    }

    @PutMapping("/{notificationId}/read")
    public NotificationResponse markRead(@PathVariable Long notificationId, Authentication authentication) {
        return notificationService.markRead(notificationId, AuthContext.currentUserId(authentication));
    }
}
