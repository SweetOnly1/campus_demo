package com.campus.share.service;

import com.campus.share.dto.PageResponse;
import com.campus.share.dto.ReportCreateRequest;
import com.campus.share.dto.ReportResponse;
import com.campus.share.entity.Item;
import com.campus.share.entity.Report;
import com.campus.share.entity.ReportStatus;
import com.campus.share.entity.User;
import com.campus.share.entity.UserRole;
import com.campus.share.exception.ApiException;
import com.campus.share.mapper.ItemMapper;
import com.campus.share.mapper.ReportMapper;
import com.campus.share.mapper.UserMapper;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportMapper reportMapper;
    private final UserMapper userMapper;
    private final ItemMapper itemMapper;
    private final NotificationService notificationService;

    @Transactional
    public ReportResponse create(Long reporterUserId, ReportCreateRequest request) {
        validateReportTarget(request.getReportedUserId(), request.getReportedItemId());

        User reporter = userMapper.findById(reporterUserId);
        if (reporter == null) {
            throw new ApiException("Reporter not found");
        }
        User reportedUser = request.getReportedUserId() == null ? null : userMapper.findById(request.getReportedUserId());
        if (request.getReportedUserId() != null && reportedUser == null) {
            throw new ApiException("Reported user not found");
        }
        Item reportedItem = request.getReportedItemId() == null ? null : itemMapper.findById(request.getReportedItemId());
        if (request.getReportedItemId() != null && reportedItem == null) {
            throw new ApiException("Reported item not found");
        }

        Report report = new Report();
        report.setReporterUserId(reporterUserId);
        report.setReporter(reporter);
        report.setReportedUserId(request.getReportedUserId());
        report.setReportedUser(reportedUser);
        report.setReportedItemId(request.getReportedItemId());
        report.setReportedItem(reportedItem);
        report.setReportReason(request.getReportReason().trim());
        report.setReportStatus(ReportStatus.UNRESOLVED);
        report.setResolutionNote(null);
        report.setResolvedAt(null);

        reportMapper.insert(report);
        notifyAdmins(report);
        return toResponse(report);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReportResponse> searchForAdmin(
            ReportStatus status, String keyword, LocalDateTime createdAfter, LocalDateTime createdBefore, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), 50);
        int offset = Math.max(page, 0) * safeSize;

        long totalElements = reportMapper.searchForAdminCount(status, normalize(keyword), createdAfter, createdBefore);
        List<Report> reports = reportMapper.searchForAdmin(status, normalize(keyword), createdAfter, createdBefore, offset, safeSize);

        List<ReportResponse> content = reports.stream().map(this::toResponse).toList();
        int totalPages = (int) Math.ceil((double) totalElements / safeSize);
        return new PageResponse<>(content, Math.max(page, 0), safeSize, totalElements, totalPages);
    }

    @Transactional
    public ReportResponse resolve(Long reportId, String resolutionNote, Integer deductPoints) {
        Report report = reportMapper.findById(reportId);
        if (report == null) {
            throw new ApiException("Report not found");
        }
        if (report.getReportStatus() == ReportStatus.RESOLVED) {
            throw new ApiException("Report already resolved");
        }

        int penalty = deductPoints == null ? 0 : Math.max(0, deductPoints);
        User penalizedUser = getPenalizedUser(report);
        if (penalty > 0 && penalizedUser != null) {
            int currentScore = penalizedUser.getReputationScore() == null ? 100 : penalizedUser.getReputationScore();
            int nextScore = Math.max(0, currentScore - penalty);
            penalizedUser.setReputationScore(nextScore);
            userMapper.update(penalizedUser);

            String penaltyContent = "你被举报的内容已由管理员处理，信誉分扣除 " + penalty + " 分，当前信誉分：" + nextScore;
            Long relatedItemId = report.getReportedItem() == null ? null : report.getReportedItem().getItemId();
            notificationService.createNotification(
                    penalizedUser.getUserId(),
                    "举报处理结果",
                    penaltyContent,
                    relatedItemId,
                    null
            );
        }

        report.setReportStatus(ReportStatus.RESOLVED);
        report.setResolutionNote(normalize(resolutionNote));
        report.setResolvedAt(LocalDateTime.now());
        reportMapper.update(report);

        notificationService.createNotification(
                report.getReporter().getUserId(),
                "你的举报已处理",
                "你提交的举报（ID: " + report.getReportId() + "）已被管理员处理",
                report.getReportedItem() == null ? null : report.getReportedItem().getItemId(),
                null
        );
        return toResponse(report);
    }

    @Transactional
    public void delete(Long reportId) {
        Report report = reportMapper.findById(reportId);
        if (report == null) {
            throw new ApiException("Report not found");
        }
        reportMapper.deleteById(reportId);
    }

    private void validateReportTarget(Long reportedUserId, Long reportedItemId) {
        boolean hasReportedUser = reportedUserId != null;
        boolean hasReportedItem = reportedItemId != null;
        if (hasReportedUser == hasReportedItem) {
            throw new ApiException("Exactly one target is required: reportedUserId or reportedItemId");
        }
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private ReportResponse toResponse(Report report) {
        return ReportResponse.builder()
                .reportId(report.getReportId())
                .reporterUserId(report.getReporter().getUserId())
                .reporterName(report.getReporter().getFullName())
                .reportedUserId(report.getReportedUser() == null ? null : report.getReportedUser().getUserId())
                .reportedUserName(report.getReportedUser() == null ? null : report.getReportedUser().getFullName())
                .reportedItemId(report.getReportedItem() == null ? null : report.getReportedItem().getItemId())
                .reportedItemName(report.getReportedItem() == null ? null : report.getReportedItem().getItemName())
                .reportReason(report.getReportReason())
                .reportStatus(report.getReportStatus())
                .resolutionNote(report.getResolutionNote())
                .createdAt(report.getCreatedAt())
                .resolvedAt(report.getResolvedAt())
                .build();
    }

    private void notifyAdmins(Report report) {
        String target = report.getReportedItem() != null
                ? "物品：" + report.getReportedItem().getItemName()
                : "用户：" + report.getReportedUser().getFullName();
        String content = report.getReporter().getFullName() + " 提交了新举报，目标" + target;
        Long relatedItemId = report.getReportedItem() == null ? null : report.getReportedItem().getItemId();

        userMapper.findByUserRoleAndEnabledTrue(UserRole.ADMIN).forEach(admin -> {
            notificationService.createNotification(
                    admin.getUserId(),
                    "新的举报待处理",
                    content,
                    relatedItemId,
                    null
            );
        });
    }

    private User getPenalizedUser(Report report) {
        if (report.getReportedUser() != null) {
            return report.getReportedUser();
        }
        if (report.getReportedItem() != null) {
            return report.getReportedItem().getDonor();
        }
        return null;
    }
}
