package com.campus.share.repository;

import com.campus.share.entity.ItemMessage;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemMessageRepository extends JpaRepository<ItemMessage, Long> {

    List<ItemMessage> findByItemItemIdOrderByCreatedAtAsc(Long itemId);

    @Query("""
            SELECT m FROM ItemMessage m
            WHERE (:keyword IS NULL OR
                    LOWER(m.messageContent) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(COALESCE(m.sender.fullName, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(COALESCE(m.item.itemName, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:itemId IS NULL OR m.item.itemId = :itemId)
              AND (:senderUserId IS NULL OR m.sender.userId = :senderUserId)
              AND (:createdAfter IS NULL OR m.createdAt >= :createdAfter)
              AND (:createdBefore IS NULL OR m.createdAt <= :createdBefore)
            ORDER BY m.createdAt DESC
            """)
    Page<ItemMessage> searchForAdmin(
            @Param("keyword") String keyword,
            @Param("itemId") Long itemId,
            @Param("senderUserId") Long senderUserId,
            @Param("createdAfter") LocalDateTime createdAfter,
            @Param("createdBefore") LocalDateTime createdBefore,
            Pageable pageable
    );

    boolean existsByItemItemId(Long itemId);

    void deleteByItemItemId(Long itemId);

    boolean existsBySenderUserId(Long senderUserId);

    void deleteBySenderUserId(Long senderUserId);
}
