package com.campus.share.mapper;

import com.campus.share.entity.Report;
import com.campus.share.entity.ReportStatus;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ReportMapper {

    Report findById(@Param("reportId") Long reportId);

    List<Report> searchForAdmin(@Param("status") ReportStatus status,
                                @Param("keyword") String keyword,
                                @Param("createdAfter") LocalDateTime createdAfter,
                                @Param("createdBefore") LocalDateTime createdBefore,
                                @Param("offset") int offset,
                                @Param("limit") int limit);

    long searchForAdminCount(@Param("status") ReportStatus status,
                             @Param("keyword") String keyword,
                             @Param("createdAfter") LocalDateTime createdAfter,
                             @Param("createdBefore") LocalDateTime createdBefore);

    boolean existsByReporterUserId(@Param("reporterUserId") Long reporterUserId);

    boolean existsByReportedUserUserId(@Param("reportedUserId") Long reportedUserId);

    boolean existsByReportedItemItemId(@Param("itemId") Long itemId);

    void deleteByReportedItemItemId(@Param("itemId") Long itemId);

    void deleteByReporterUserIdOrReportedUserUserId(@Param("reporterUserId") Long reporterUserId,
                                                     @Param("reportedUserId") Long reportedUserId);

    void insert(Report report);

    void update(Report report);

    void deleteById(@Param("reportId") Long reportId);
}
