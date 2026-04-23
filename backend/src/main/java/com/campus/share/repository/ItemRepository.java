package com.campus.share.repository;

import com.campus.share.entity.Item;
import com.campus.share.entity.ItemApprovalStatus;
import com.campus.share.entity.ItemStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemRepository extends JpaRepository<Item, Long> {

    List<Item> findByDonorUserIdOrderByCreatedAtDesc(Long donorId);

    Optional<Item> findByItemIdAndDonorUserId(Long itemId, Long donorId);

    @Query("""
            SELECT i FROM Item i
            WHERE i.itemStatus = :status
              AND i.approvalStatus = :approvalStatus
              AND (:keyword IS NULL OR
                LOWER(i.itemName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                LOWER(i.category) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                LOWER(i.itemDescription) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:category IS NULL OR i.category = :category)
              AND (:createdAfter IS NULL OR i.createdAt >= :createdAfter)
              AND (:createdBefore IS NULL OR i.createdAt <= :createdBefore)
            """)
    Page<Item> findAvailableByFilters(
            @Param("status") ItemStatus status,
            @Param("approvalStatus") ItemApprovalStatus approvalStatus,
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("createdAfter") LocalDateTime createdAfter,
            @Param("createdBefore") LocalDateTime createdBefore,
            Pageable pageable
    );

    @Query("""
            SELECT i FROM Item i
            WHERE (:keyword IS NULL OR
                    LOWER(i.itemName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(i.category) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(i.itemDescription) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:category IS NULL OR i.category = :category)
              AND (:itemStatus IS NULL OR i.itemStatus = :itemStatus)
              AND (:approvalStatus IS NULL OR i.approvalStatus = :approvalStatus)
              AND (:createdAfter IS NULL OR i.createdAt >= :createdAfter)
              AND (:createdBefore IS NULL OR i.createdAt <= :createdBefore)
            ORDER BY i.createdAt DESC
            """)
    Page<Item> searchForAdmin(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("itemStatus") ItemStatus itemStatus,
            @Param("approvalStatus") ItemApprovalStatus approvalStatus,
            @Param("createdAfter") LocalDateTime createdAfter,
            @Param("createdBefore") LocalDateTime createdBefore,
            Pageable pageable
    );

    boolean existsByDonorUserId(Long donorUserId);

        long countByCategory(String category);

        @Modifying
        @Query("UPDATE Item i SET i.category = :newCategory WHERE i.category = :oldCategory")
        int bulkRenameCategory(@Param("oldCategory") String oldCategory, @Param("newCategory") String newCategory);
}
