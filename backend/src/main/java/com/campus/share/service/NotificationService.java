package com.campus.share.service;

import com.campus.share.dto.NotificationResponse;
import com.campus.share.entity.Notification;
import com.campus.share.entity.User;
import com.campus.share.exception.ApiException;
import com.campus.share.repository.NotificationRepository;
import com.campus.share.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Transactional
    public void createNotification(Long recipientUserId, String title, String content, Long itemId, Long claimId) {
        User recipient = userRepository.findById(recipientUserId)
                .orElseThrow(() -> new ApiException("Recipient not found"));

        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setRead(false);
        notification.setRelatedItemId(itemId);
        notification.setRelatedClaimId(claimId);
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> listMyNotifications(Long currentUserId) {
        return notificationRepository.findByRecipientUserIdOrderByCreatedAtDesc(currentUserId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public NotificationResponse markRead(Long notificationId, Long currentUserId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ApiException("Notification not found"));
        if (!notification.getRecipient().getUserId().equals(currentUserId)) {
            throw new ApiException("No permission to modify this notification");
        }
        notification.setRead(true);
        return toResponse(notificationRepository.save(notification));
    }

    private NotificationResponse toResponse(Notification notification) {
        return NotificationResponse.builder()
                .notificationId(notification.getNotificationId())
                .title(notification.getTitle())
                .content(notification.getContent())
                .read(notification.isRead())
                .relatedItemId(notification.getRelatedItemId())
                .relatedClaimId(notification.getRelatedClaimId())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
