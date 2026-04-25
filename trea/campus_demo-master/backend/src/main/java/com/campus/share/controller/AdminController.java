package com.campus.share.controller;

import com.campus.share.dto.ActivityResponse;
import com.campus.share.dto.ActivityUpsertRequest;
import com.campus.share.dto.AdminItemUpdateRequest;
import com.campus.share.dto.AdminUserUpdateRequest;
import com.campus.share.dto.AdminUserResponse;
import com.campus.share.dto.AdminUserVerificationRequest;
import com.campus.share.dto.ItemCategoryResponse;
import com.campus.share.dto.ItemCategoryUpsertRequest;
import java.util.Map;
import com.campus.share.dto.ItemCreateRequest;
import com.campus.share.dto.ItemMessageResponse;
import com.campus.share.dto.ItemResponse;
import com.campus.share.dto.PageResponse;
import com.campus.share.dto.ReportResolveRequest;
import com.campus.share.dto.ReportResponse;
import com.campus.share.entity.ItemApprovalStatus;
import com.campus.share.entity.ItemStatus;
import com.campus.share.entity.ReportStatus;
import com.campus.share.entity.UserRole;
import com.campus.share.security.AuthContext;
import com.campus.share.service.ActivityService;
import com.campus.share.service.AdminService;
import com.campus.share.service.ExportService;
import com.campus.share.service.ReportService;
import jakarta.validation.Valid;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final ReportService reportService;
    private final ActivityService activityService;
    private final ExportService exportService;

    @GetMapping("/users")
    public PageResponse<AdminUserResponse> searchUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return adminService.searchUsers(keyword, role, enabled, page, size);
    }

    @PutMapping("/users/{userId}/disable")
    public AdminUserResponse disableUser(@PathVariable Long userId, Authentication authentication) {
        Long currentAdminId = AuthContext.currentUserId(authentication);
        return adminService.setUserEnabled(userId, false, currentAdminId);
    }

    @PutMapping("/users/{userId}/enable")
    public AdminUserResponse enableUser(@PathVariable Long userId, Authentication authentication) {
        Long currentAdminId = AuthContext.currentUserId(authentication);
        return adminService.setUserEnabled(userId, true, currentAdminId);
    }

    @DeleteMapping("/users/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long userId, Authentication authentication) {
        Long currentAdminId = AuthContext.currentUserId(authentication);
        adminService.deleteUser(userId, currentAdminId);
    }

    @PutMapping("/users/{userId}")
    public AdminUserResponse updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody AdminUserUpdateRequest request,
            Authentication authentication) {
        Long currentAdminId = AuthContext.currentUserId(authentication);
        return adminService.updateUser(userId, currentAdminId, request);
    }

    @PutMapping("/users/{userId}/verification")
    public AdminUserResponse reviewUserVerification(
            @PathVariable Long userId,
            @Valid @RequestBody AdminUserVerificationRequest request) {
        return adminService.reviewUserVerification(userId, request);
    }

    @GetMapping("/items")
    public PageResponse<ItemResponse> searchItems(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) ItemStatus itemStatus,
            @RequestParam(required = false) ItemApprovalStatus approvalStatus,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createdAfter,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createdBefore,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return adminService.searchItems(keyword, category, itemStatus, approvalStatus, createdAfter, createdBefore, page, size);
    }

    @PostMapping(value = "/items", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse createItem(
            @RequestPart("item") @Valid ItemCreateRequest request,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam(required = false) Long donorUserId,
            Authentication authentication) {
        Long currentAdminId = AuthContext.currentUserId(authentication);
        return adminService.createItem(request, imageFile, donorUserId, currentAdminId);
    }

    @PutMapping("/reviews/items/{itemId}/approve")
    public ItemResponse approveItem(@PathVariable Long itemId) {
        return adminService.approveItem(itemId);
    }

    @PutMapping("/reviews/items/bulk-approve")
    public Map<String, Object> bulkApproveItems() {
        int count = adminService.bulkApprovePendingItems();
        return Map.of("approvedCount", count);
    }

    @PutMapping("/reviews/items/{itemId}/reject")
    public ItemResponse rejectItem(@PathVariable Long itemId) {
        return adminService.rejectItem(itemId);
    }

    @PutMapping("/items/{itemId}/off-shelf")
    public ItemResponse forceOffShelfItem(@PathVariable Long itemId) {
        return adminService.forceOffShelfItem(itemId);
    }

    @PutMapping("/items/{itemId}/restore")
    public ItemResponse restoreItem(@PathVariable Long itemId) {
        return adminService.restoreItem(itemId);
    }

    @DeleteMapping("/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(@PathVariable Long itemId) {
        adminService.deleteItem(itemId);
    }

    @PutMapping("/items/{itemId}")
    public ItemResponse updateItem(@PathVariable Long itemId, @Valid @RequestBody AdminItemUpdateRequest request) {
        return adminService.updateItem(itemId, request);
    }

    @PutMapping("/items/{itemId}/image")
    public ItemResponse updateItemImage(@PathVariable Long itemId, @RequestParam("imageFile") MultipartFile imageFile) {
        return adminService.updateItemImage(itemId, imageFile);
    }

    @GetMapping("/item-categories")
    public List<ItemCategoryResponse> listItemCategories() {
        return adminService.listCategories();
    }

    @PostMapping("/item-categories")
    @ResponseStatus(HttpStatus.CREATED)
    public ItemCategoryResponse createItemCategory(@Valid @RequestBody ItemCategoryUpsertRequest request) {
        return adminService.createCategory(request);
    }

    @PutMapping("/item-categories/{categoryId}")
    public ItemCategoryResponse updateItemCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody ItemCategoryUpsertRequest request) {
        return adminService.updateCategory(categoryId, request);
    }

    @DeleteMapping("/item-categories/{categoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItemCategory(@PathVariable Long categoryId) {
        adminService.deleteCategory(categoryId);
    }

    @GetMapping("/reviews/messages")
    public PageResponse<ItemMessageResponse> searchMessages(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long itemId,
            @RequestParam(required = false) Long senderUserId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createdAfter,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createdBefore,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return adminService.searchItemMessages(keyword, itemId, senderUserId, createdAfter, createdBefore, page, size);
    }

    @DeleteMapping("/reviews/messages/{messageId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMessage(@PathVariable Long messageId) {
        adminService.deleteItemMessage(messageId);
    }

    @GetMapping("/reports")
    public PageResponse<ReportResponse> searchReports(
            @RequestParam(required = false) ReportStatus status,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createdAfter,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createdBefore,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return reportService.searchForAdmin(status, keyword, createdAfter, createdBefore, page, size);
    }

    @PutMapping("/reports/{reportId}/resolve")
    public ReportResponse resolveReport(
            @PathVariable Long reportId,
            @Valid @RequestBody(required = false) ReportResolveRequest request) {
        String note = request == null ? null : request.getResolutionNote();
        Integer deductPoints = request == null ? null : request.getDeductPoints();
        return reportService.resolve(reportId, note, deductPoints);
    }

    @DeleteMapping("/reports/{reportId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReport(@PathVariable Long reportId) {
        reportService.delete(reportId);
    }

    @GetMapping("/activities")
    public PageResponse<ActivityResponse> searchActivities(
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return activityService.searchForAdmin(teacherId, keyword, startDate, endDate, page, size);
    }

    @PostMapping("/activities")
    @ResponseStatus(HttpStatus.CREATED)
    public ActivityResponse createActivity(@Valid @RequestBody ActivityUpsertRequest request) {
        return activityService.create(request);
    }

    @PutMapping("/activities/{activityId}")
    public ActivityResponse updateActivity(@PathVariable Long activityId, @Valid @RequestBody ActivityUpsertRequest request) {
        return activityService.update(activityId, request);
    }

    @DeleteMapping("/activities/{activityId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteActivity(@PathVariable Long activityId) {
        activityService.delete(activityId);
    }

    @GetMapping("/export/users")
    public ResponseEntity<byte[]> exportUsers() throws IOException {
        byte[] data = exportService.exportUsers();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "users.xlsx");
        return new ResponseEntity<>(data, headers, HttpStatus.OK);
    }

    @GetMapping("/export/items")
    public ResponseEntity<byte[]> exportItems() throws IOException {
        byte[] data = exportService.exportItems();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "items.xlsx");
        return new ResponseEntity<>(data, headers, HttpStatus.OK);
    }

    @GetMapping("/export/reports")
    public ResponseEntity<byte[]> exportReports() throws IOException {
        byte[] data = exportService.exportReports();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "reports.xlsx");
        return new ResponseEntity<>(data, headers, HttpStatus.OK);
    }
}
