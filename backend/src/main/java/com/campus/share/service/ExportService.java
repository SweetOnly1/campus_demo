package com.campus.share.service;

import com.campus.share.dto.AdminUserResponse;
import com.campus.share.dto.ActivityDonationResponse;
import com.campus.share.dto.ItemResponse;
import com.campus.share.dto.ReportResponse;
import com.campus.share.entity.ActivityDonation;
import com.campus.share.entity.ActivityDonationStatus;
import com.campus.share.mapper.ActivityDonationMapper;
import com.campus.share.entity.UserRole;
import com.campus.share.entity.ItemApprovalStatus;
import com.campus.share.entity.ItemStatus;
import com.campus.share.entity.ReportStatus;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ExportService {

    private final AdminService adminService;
    private final ReportService reportService;
    private final ActivityDonationMapper activityDonationMapper;

    public ExportService(AdminService adminService, ReportService reportService, ActivityDonationMapper activityDonationMapper) {
        this.adminService = adminService;
        this.reportService = reportService;
        this.activityDonationMapper = activityDonationMapper;
    }

    public byte[] exportUsers() throws IOException {
        List<AdminUserResponse> users = adminService.searchUsers(null, null, null, 0, 10000).getContent();

        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("用户数据");
            Row header = sheet.createRow(0);
            String[] cols = {"ID", "姓名", "学号", "手机号", "角色", "认证状态", "信誉分", "启用状态", "注册时间"};
            for (int i = 0; i < cols.length; i++) {
                header.createCell(i).setCellValue(cols[i]);
            }

            for (int i = 0; i < users.size(); i++) {
                AdminUserResponse u = users.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(u.getUserId());
                row.createCell(1).setCellValue(u.getFullName());
                row.createCell(2).setCellValue(u.getStudentNo() != null ? u.getStudentNo() : "");
                row.createCell(3).setCellValue(u.getPhoneNumber() != null ? u.getPhoneNumber() : "");
                row.createCell(4).setCellValue(u.getRole() != null ? u.getRole().toString() : "");
                row.createCell(5).setCellValue(u.getVerificationStatus() != null ? u.getVerificationStatus().toString() : "");
                row.createCell(6).setCellValue(u.getReputationScore() != null ? u.getReputationScore() : 0);
                row.createCell(7).setCellValue(u.isEnabled() ? "启用" : "禁用");
                row.createCell(8).setCellValue(u.getRegisteredAt() != null ? u.getRegisteredAt().toString() : "");
            }

            for (int i = 0; i < cols.length; i++) {
                sheet.autoSizeColumn(i);
            }
            wb.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportItems() throws IOException {
        List<ItemResponse> items = adminService.searchItems(null, null, null, null, null, null, 0, 10000).getContent();

        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("物品数据");
            Row header = sheet.createRow(0);
            String[] cols = {"ID", "物品名称", "分类", "发布者", "物品状态", "审核状态", "取件地点", "创建时间"};
            for (int i = 0; i < cols.length; i++) {
                header.createCell(i).setCellValue(cols[i]);
            }

            for (int i = 0; i < items.size(); i++) {
                ItemResponse it = items.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(it.getItemId());
                row.createCell(1).setCellValue(it.getItemName());
                row.createCell(2).setCellValue(it.getCategory() != null ? it.getCategory() : "");
                row.createCell(3).setCellValue(it.getDonorName() != null ? it.getDonorName() : "");
                row.createCell(4).setCellValue(it.getItemStatus() != null ? it.getItemStatus().toString() : "");
                row.createCell(5).setCellValue(it.getApprovalStatus() != null ? it.getApprovalStatus().toString() : "");
                row.createCell(6).setCellValue(it.getPickupLocation() != null ? it.getPickupLocation() : "");
                row.createCell(7).setCellValue(it.getCreatedAt() != null ? it.getCreatedAt().toString() : "");
            }

            for (int i = 0; i < cols.length; i++) {
                sheet.autoSizeColumn(i);
            }
            wb.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportReports() throws IOException {
        List<ReportResponse> reports = reportService.searchForAdmin(null, null, null, null, 0, 10000).getContent();

        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("举报数据");
            Row header = sheet.createRow(0);
            String[] cols = {"ID", "举报人", "被举报用户", "被举报物品", "举报原因", "状态", "创建时间"};
            for (int i = 0; i < cols.length; i++) {
                header.createCell(i).setCellValue(cols[i]);
            }

            for (int i = 0; i < reports.size(); i++) {
                ReportResponse r = reports.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(r.getReportId());
                row.createCell(1).setCellValue(r.getReporterName() != null ? r.getReporterName() : "");
                row.createCell(2).setCellValue(r.getReportedUserName() != null ? r.getReportedUserName() : "");
                row.createCell(3).setCellValue(r.getReportedItemName() != null ? r.getReportedItemName() : "");
                row.createCell(4).setCellValue(r.getReportReason() != null ? r.getReportReason() : "");
                row.createCell(5).setCellValue(r.getReportStatus() != null ? r.getReportStatus().toString() : "");
                row.createCell(6).setCellValue(r.getCreatedAt() != null ? r.getCreatedAt().toString() : "");
            }

            for (int i = 0; i < cols.length; i++) {
                sheet.autoSizeColumn(i);
            }
            wb.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportActivityDonations(Long activityId) throws IOException {
        List<ActivityDonation> donations = activityDonationMapper.findByActivityActivityIdOrderBySubmittedAtDesc(activityId);

        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("活动捐赠数据");
            Row header = sheet.createRow(0);
            String[] cols = {"ID", "学生姓名", "物品名称", "说明", "联系方式", "状态", "提交时间"};
            for (int i = 0; i < cols.length; i++) {
                header.createCell(i).setCellValue(cols[i]);
            }

            for (int i = 0; i < donations.size(); i++) {
                ActivityDonation d = donations.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(d.getDonationId());
                row.createCell(1).setCellValue(d.getStudent() != null ? d.getStudent().getFullName() : "");
                row.createCell(2).setCellValue(d.getDonationItemName() != null ? d.getDonationItemName() : "");
                row.createCell(3).setCellValue(d.getDonationDescription() != null ? d.getDonationDescription() : "");
                row.createCell(4).setCellValue(d.getContactInfo() != null ? d.getContactInfo() : "");
                row.createCell(5).setCellValue(formatDonationStatus(d.getDonationStatus()));
                row.createCell(6).setCellValue(d.getSubmittedAt() != null ? d.getSubmittedAt().toString() : "");
            }

            for (int i = 0; i < cols.length; i++) {
                sheet.autoSizeColumn(i);
            }
            wb.write(out);
            return out.toByteArray();
        }
    }

    private String formatDonationStatus(ActivityDonationStatus status) {
        if (status == null) return "";
        return switch (status) {
            case SUBMITTED -> "待处理";
            case ACCEPTED -> "已通过";
            case REJECTED -> "已拒绝";
        };
    }
}
