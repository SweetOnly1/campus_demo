package com.campus.share.mapper;

import com.campus.share.entity.Notification;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface NotificationMapper {

    List<Notification> findByRecipientUserIdOrderByCreatedAtDesc(@Param("recipientUserId") Long recipientUserId);

    boolean existsByRelatedItemId(@Param("relatedItemId") Long relatedItemId);

    void deleteByRelatedItemId(@Param("relatedItemId") Long relatedItemId);

    void deleteByRelatedClaimIdIn(@Param("relatedClaimIds") List<Long> relatedClaimIds);

    boolean existsByRecipientUserId(@Param("recipientUserId") Long recipientUserId);

    void deleteByRecipientUserId(@Param("recipientUserId") Long recipientUserId);

    Notification findById(@Param("notificationId") Long notificationId);

    void insert(Notification notification);

    void update(Notification notification);
}
