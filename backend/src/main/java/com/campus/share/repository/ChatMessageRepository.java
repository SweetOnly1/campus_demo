package com.campus.share.repository;

import com.campus.share.entity.ChatMessage;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    @Query("""
            SELECT c FROM ChatMessage c
            WHERE ((c.sender.userId = :currentUserId AND c.recipient.userId = :peerUserId)
                OR (c.sender.userId = :peerUserId AND c.recipient.userId = :currentUserId))
              AND (:itemId IS NULL OR c.item.itemId = :itemId)
            ORDER BY c.createdAt ASC
            """)
    List<ChatMessage> findHistory(
            @Param("currentUserId") Long currentUserId,
            @Param("peerUserId") Long peerUserId,
            @Param("itemId") Long itemId
    );

    @Query("""
            SELECT c FROM ChatMessage c
            WHERE c.sender.userId = :currentUserId OR c.recipient.userId = :currentUserId
            ORDER BY c.createdAt DESC
            """)
    List<ChatMessage> findRecentForUser(@Param("currentUserId") Long currentUserId, Pageable pageable);

    boolean existsByItemItemId(Long itemId);

    void deleteByItemItemId(Long itemId);

    boolean existsBySenderUserIdOrRecipientUserId(Long senderUserId, Long recipientUserId);

    void deleteBySenderUserIdOrRecipientUserId(Long senderUserId, Long recipientUserId);
}
