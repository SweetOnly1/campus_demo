package com.campus.share.repository;

import com.campus.share.entity.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientUserIdOrderByCreatedAtDesc(Long recipientUserId);

    boolean existsByRelatedItemId(Long relatedItemId);

    void deleteByRelatedItemId(Long relatedItemId);

    void deleteByRelatedClaimIdIn(List<Long> relatedClaimIds);

    boolean existsByRecipientUserId(Long recipientUserId);

    void deleteByRecipientUserId(Long recipientUserId);
}
