package com.campus.share.repository;

import com.campus.share.entity.Report;
import com.campus.share.entity.ReportStatus;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReportRepository extends JpaRepository<Report, Long> {

    @Query("""
                                                SELECT r FROM Report r
                                                LEFT JOIN r.reporter reporter
                                                LEFT JOIN r.reportedUser reportedUser
                                                LEFT JOIN r.reportedItem reportedItem
            WHERE (:status IS NULL OR r.reportStatus = :status)
              AND (:keyword IS NULL OR
                    LOWER(r.reportReason) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                                                                                LOWER(COALESCE(reporter.fullName, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                                                                                LOWER(COALESCE(reportedUser.fullName, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                                                                                LOWER(COALESCE(reportedItem.itemName, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:createdAfter IS NULL OR r.createdAt >= :createdAfter)
              AND (:createdBefore IS NULL OR r.createdAt <= :createdBefore)
            ORDER BY r.createdAt DESC
            """)
    Page<Report> searchForAdmin(
            @Param("status") ReportStatus status,
            @Param("keyword") String keyword,
            @Param("createdAfter") LocalDateTime createdAfter,
            @Param("createdBefore") LocalDateTime createdBefore,
            Pageable pageable
    );

    boolean existsByReporterUserId(Long reporterUserId);

    boolean existsByReportedUserUserId(Long reportedUserId);

    boolean existsByReportedItemItemId(Long itemId);

    void deleteByReportedItemItemId(Long itemId);

    void deleteByReporterUserIdOrReportedUserUserId(Long reporterUserId, Long reportedUserId);
}
