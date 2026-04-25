package com.campus.share.service;

import com.campus.share.config.AdminAccountProperties;
import com.campus.share.dto.AdminItemUpdateRequest;
import com.campus.share.dto.AdminUserUpdateRequest;
import com.campus.share.dto.AdminUserResponse;
import com.campus.share.dto.AdminUserVerificationRequest;
import com.campus.share.dto.ItemCategoryResponse;
import com.campus.share.dto.ItemCategoryUpsertRequest;
import com.campus.share.dto.ItemCreateRequest;
import com.campus.share.dto.ItemMessageResponse;
import com.campus.share.dto.ItemResponse;
import com.campus.share.dto.PageResponse;
import com.campus.share.entity.Claim;
import com.campus.share.entity.ItemCategory;
import com.campus.share.entity.Item;
import com.campus.share.entity.ItemApprovalStatus;
import com.campus.share.entity.ItemMessage;
import com.campus.share.entity.ItemStatus;
import com.campus.share.entity.User;
import com.campus.share.entity.UserRole;
import com.campus.share.entity.UserVerificationStatus;
import com.campus.share.exception.ApiException;
import com.campus.share.mapper.ActivityDonationMapper;
import com.campus.share.mapper.ActivityMapper;
import com.campus.share.mapper.ChatMessageMapper;
import com.campus.share.mapper.ClaimMapper;
import com.campus.share.mapper.ItemCategoryMapper;
import com.campus.share.mapper.ItemMessageMapper;
import com.campus.share.mapper.ItemMapper;
import com.campus.share.mapper.NotificationMapper;
import com.campus.share.mapper.ReportMapper;
import com.campus.share.mapper.RevokedTokenMapper;
import com.campus.share.mapper.UserMapper;
import com.campus.share.service.storage.FileStorageService;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminAccountProperties adminAccountProperties;
    private final UserMapper userMapper;
    private final ItemCategoryMapper itemCategoryMapper;
    private final ItemMapper itemMapper;
    private final ItemMessageMapper itemMessageMapper;
    private final ClaimMapper claimMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final NotificationMapper notificationMapper;
    private final RevokedTokenMapper revokedTokenMapper;
    private final ActivityMapper activityMapper;
    private final ActivityDonationMapper activityDonationMapper;
    private final ReportMapper reportMapper;
    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public PageResponse<AdminUserResponse> searchUsers(
            String keyword, UserRole role, Boolean enabled, int page, int size) {
        String safeKeyword = normalize(keyword);
        int safeSize = Math.min(Math.max(size, 1), 50);
        int offset = Math.max(page, 0) * safeSize;

        long totalElements = userMapper.searchForAdminCount(safeKeyword, role, enabled);
        List<User> users = userMapper.searchForAdmin(safeKeyword, role, enabled, offset, safeSize);

        List<AdminUserResponse> content = users.stream().map(this::toAdminUserResponse).toList();
        int totalPages = (int) Math.ceil((double) totalElements / safeSize);
        return new PageResponse<>(content, Math.max(page, 0), safeSize, totalElements, totalPages);
    }

    @Transactional
    public AdminUserResponse setUserEnabled(Long userId, boolean enabled, Long currentAdminId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new ApiException("用户不存在");
        }
        if (isFixedAdmin(user) && !enabled) {
            throw new ApiException("固定管理员账号不可禁用");
        }
        if (userId.equals(currentAdminId) && !enabled) {
            throw new ApiException("不能禁用当前登录账号");
        }
        user.setEnabled(enabled);
        userMapper.update(user);
        return toAdminUserResponse(user);
    }

    @Transactional
    public void deleteUser(Long userId, Long currentAdminId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new ApiException("用户不存在");
        }
        if (isFixedAdmin(user)) {
            throw new ApiException("固定管理员账号不可删除");
        }
        if (userId.equals(currentAdminId)) {
            throw new ApiException("不能删除当前登录账号");
        }
        cleanupUserRelatedData(userId);
        revokedTokenMapper.deleteByUserId(userId);
        userMapper.deleteById(userId);
    }

    @Transactional
    public AdminUserResponse updateUser(Long userId, Long currentAdminId, AdminUserUpdateRequest request) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new ApiException("用户不存在");
        }
        if (userId.equals(currentAdminId) && Boolean.FALSE.equals(request.getEnabled())) {
            throw new ApiException("不能禁用当前登录账号");
        }
        if (isFixedAdmin(user) && request.getRole() != UserRole.ADMIN) {
            throw new ApiException("固定管理员角色不可修改");
        }
        if (isFixedAdmin(user) && Boolean.FALSE.equals(request.getEnabled())) {
            throw new ApiException("固定管理员账号不可禁用");
        }

        user.setFullName(request.getFullName().trim());
        user.setUserRole(request.getRole());
        user.setEnabled(request.getEnabled());
        user.setReputationScore(request.getReputationScore());
        userMapper.update(user);
        return toAdminUserResponse(user);
    }

    @Transactional
    public AdminUserResponse reviewUserVerification(Long userId, AdminUserVerificationRequest request) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new ApiException("用户不存在");
        }
        if (isFixedAdmin(user)) {
            throw new ApiException("固定管理员认证状态不可修改");
        }

        if (Boolean.TRUE.equals(request.getApproved())) {
            user.setVerificationStatus(UserVerificationStatus.APPROVED);
            user.setVerificationRejectReason(null);
        } else {
            String reason = normalize(request.getRejectReason());
            if (reason == null) {
                throw new ApiException("请填写驳回原因");
            }
            user.setVerificationStatus(UserVerificationStatus.REJECTED);
            user.setVerificationRejectReason(reason);
        }
        user.setVerificationReviewedAt(LocalDateTime.now());
        userMapper.update(user);
        return toAdminUserResponse(user);
    }

    @Transactional(readOnly = true)
    public PageResponse<ItemResponse> searchItems(
            String keyword,
            String category,
            ItemStatus itemStatus,
            ItemApprovalStatus approvalStatus,
            LocalDateTime createdAfter,
            LocalDateTime createdBefore,
            int page,
            int size) {
        int safeSize = Math.min(Math.max(size, 1), 50);
        int offset = Math.max(page, 0) * safeSize;

        long totalElements = itemMapper.searchForAdminCount(
                normalize(keyword), normalize(category), itemStatus, approvalStatus,
                createdAfter, createdBefore);
        List<Item> items = itemMapper.searchForAdmin(
                normalize(keyword), normalize(category), itemStatus, approvalStatus,
                createdAfter, createdBefore, offset, safeSize);

        List<ItemResponse> content = items.stream().map(this::toItemResponse).toList();
        int totalPages = (int) Math.ceil((double) totalElements / safeSize);
        return new PageResponse<>(content, Math.max(page, 0), safeSize, totalElements, totalPages);
    }

    @Transactional
    public ItemResponse createItem(ItemCreateRequest request, MultipartFile imageFile, Long donorUserId, Long currentAdminId) {
        Long targetDonorId = donorUserId != null ? donorUserId : currentAdminId;
        User donor = userMapper.findById(targetDonorId);
        if (donor == null) {
            throw new ApiException("发布者用户不存在");
        }
        if (!donor.isEnabled()) {
            throw new ApiException("发布者用户已被禁用");
        }

        String category = request.getCategory().trim();
        ensureCategoryExists(category);

        Item item = new Item();
        item.setDonorId(targetDonorId);
        item.setDonor(donor);
        item.setItemName(request.getItemName().trim());
        item.setCategory(category);
        item.setItemDescription(request.getItemDescription().trim());
        item.setPickupLocation(request.getPickupLocation().trim());
        item.setImageUrl(fileStorageService.storeImage(imageFile));
        item.setItemStatus(ItemStatus.AVAILABLE);
        item.setApprovalStatus(ItemApprovalStatus.APPROVED);

        itemMapper.insert(item);
        return toItemResponse(item);
    }

    @Transactional
    public int bulkApprovePendingItems() {
        return itemMapper.bulkApprovePendingItems();
    }

    public ItemResponse approveItem(Long itemId) {
        Item item = itemMapper.findById(itemId);
        if (item == null) {
            throw new ApiException("物品不存在");
        }
        item.setApprovalStatus(ItemApprovalStatus.APPROVED);
        itemMapper.update(item);
        return toItemResponse(item);
    }

    @Transactional
    public ItemResponse rejectItem(Long itemId) {
        Item item = itemMapper.findById(itemId);
        if (item == null) {
            throw new ApiException("物品不存在");
        }
        item.setApprovalStatus(ItemApprovalStatus.REJECTED);
        if (item.getItemStatus() == ItemStatus.AVAILABLE) {
            item.setItemStatus(ItemStatus.OFF_SHELF);
        }
        itemMapper.update(item);
        return toItemResponse(item);
    }

    @Transactional
    public ItemResponse forceOffShelfItem(Long itemId) {
        Item item = itemMapper.findById(itemId);
        if (item == null) {
            throw new ApiException("物品不存在");
        }
        if (item.getItemStatus() != ItemStatus.OFF_SHELF) {
            item.setItemStatus(ItemStatus.OFF_SHELF);
        }
        itemMapper.update(item);
        return toItemResponse(item);
    }

    @Transactional
    public ItemResponse restoreItem(Long itemId) {
        Item item = itemMapper.findById(itemId);
        if (item == null) {
            throw new ApiException("物品不存在");
        }
        if (item.getApprovalStatus() != ItemApprovalStatus.APPROVED) {
            throw new ApiException("仅已通过审核的物品可恢复上架");
        }
        if (item.getItemStatus() != ItemStatus.OFF_SHELF) {
            throw new ApiException("仅已下架物品可恢复");
        }
        item.setItemStatus(ItemStatus.AVAILABLE);
        itemMapper.update(item);
        return toItemResponse(item);
    }

    @Transactional
    public void deleteItem(Long itemId) {
        Item item = itemMapper.findById(itemId);
        if (item == null) {
            throw new ApiException("物品不存在");
        }
        if (hasRelatedRecordsForItem(itemId)) {
            throw new ApiException("物品存在关联业务数据，无法删除");
        }
        detachItemFromActivities(itemId);
        itemMapper.deleteById(itemId);
    }

    @Transactional
    public ItemResponse updateItem(Long itemId, AdminItemUpdateRequest request) {
        Item item = itemMapper.findById(itemId);
        if (item == null) {
            throw new ApiException("物品不存在");
        }
        String nextCategory = request.getCategory().trim();
        ensureCategoryExists(nextCategory);

        item.setItemName(request.getItemName().trim());
        item.setCategory(nextCategory);
        item.setItemDescription(request.getItemDescription().trim());
        item.setPickupLocation(request.getPickupLocation().trim());
        item.setItemStatus(request.getItemStatus());
        item.setApprovalStatus(request.getApprovalStatus());
        itemMapper.update(item);
        return toItemResponse(item);
    }

    @Transactional
    public ItemResponse updateItemImage(Long itemId, org.springframework.web.multipart.MultipartFile imageFile) {
        if (imageFile == null || imageFile.isEmpty()) {
            throw new ApiException("请上传图片文件");
        }
        Item item = itemMapper.findById(itemId);
        if (item == null) {
            throw new ApiException("物品不存在");
        }
        String oldImageUrl = item.getImageUrl();
        String newImageUrl = fileStorageService.storeImage(imageFile);
        item.setImageUrl(newImageUrl);
        itemMapper.update(item);
        fileStorageService.deleteByUrl(oldImageUrl);
        return toItemResponse(item);
    }

    @Transactional(readOnly = true)
    public List<ItemCategoryResponse> listCategories() {
        return itemCategoryMapper.findAll().stream()
                .sorted(Comparator.comparing(ItemCategory::getCategoryName, String.CASE_INSENSITIVE_ORDER))
                .map(this::toCategoryResponse)
                .toList();
    }

    @Transactional
    public ItemCategoryResponse createCategory(ItemCategoryUpsertRequest request) {
        String name = normalizeCategoryName(request.getCategoryName());
        if (itemCategoryMapper.existsByCategoryName(name)) {
            throw new ApiException("分类已存在");
        }
        ItemCategory category = new ItemCategory();
        category.setCategoryName(name);
        itemCategoryMapper.insert(category);
        return toCategoryResponse(category);
    }

    @Transactional
    public ItemCategoryResponse updateCategory(Long categoryId, ItemCategoryUpsertRequest request) {
        ItemCategory category = itemCategoryMapper.findById(categoryId);
        if (category == null) {
            throw new ApiException("分类不存在");
        }
        String nextName = normalizeCategoryName(request.getCategoryName());
        String previousName = category.getCategoryName();

        if (!previousName.equals(nextName) && itemCategoryMapper.existsByCategoryName(nextName)) {
            throw new ApiException("分类名称已存在");
        }

        if (!previousName.equals(nextName)) {
            itemMapper.bulkRenameCategory(previousName, nextName);
            category.setCategoryName(nextName);
        }
        itemCategoryMapper.update(category);
        return toCategoryResponse(category);
    }

    @Transactional
    public void deleteCategory(Long categoryId) {
        ItemCategory category = itemCategoryMapper.findById(categoryId);
        if (category == null) {
            throw new ApiException("分类不存在");
        }
        if (itemMapper.countByCategory(category.getCategoryName()) > 0) {
            throw new ApiException("分类已被物品使用，无法删除");
        }
        itemCategoryMapper.deleteById(categoryId);
    }

    @Transactional(readOnly = true)
    public PageResponse<ItemMessageResponse> searchItemMessages(
            String keyword,
            Long itemId,
            Long senderUserId,
            LocalDateTime createdAfter,
            LocalDateTime createdBefore,
            int page,
            int size) {
        int safeSize = Math.min(Math.max(size, 1), 50);
        int offset = Math.max(page, 0) * safeSize;

        long totalElements = itemMessageMapper.searchForAdminCount(
                normalize(keyword), itemId, senderUserId, createdAfter, createdBefore);
        List<ItemMessage> messages = itemMessageMapper.searchForAdmin(
                normalize(keyword), itemId, senderUserId, createdAfter, createdBefore, offset, safeSize);

        List<ItemMessageResponse> content = messages.stream().map(this::toMessageResponse).toList();
        int totalPages = (int) Math.ceil((double) totalElements / safeSize);
        return new PageResponse<>(content, Math.max(page, 0), safeSize, totalElements, totalPages);
    }

    @Transactional
    public void deleteItemMessage(Long messageId) {
        ItemMessage message = itemMessageMapper.findById(messageId);
        if (message == null) {
            throw new ApiException("留言不存在");
        }
        itemMessageMapper.deleteById(messageId);
    }

    private void cleanupUserRelatedData(Long userId) {
        List<Long> requesterClaimIds = claimMapper.findByRequesterUserIdOrderByCreatedAtDesc(userId).stream()
                .map(Claim::getClaimId)
                .toList();

        List<Item> ownedItems = itemMapper.findByDonorUserIdOrderByCreatedAtDesc(userId);
        for (Item ownedItem : ownedItems) {
            cleanupItemRelatedData(ownedItem);
        }

        if (!requesterClaimIds.isEmpty()) {
            notificationMapper.deleteByRelatedClaimIdIn(requesterClaimIds);
        }
        claimMapper.deleteByRequesterUserId(userId);

        itemMessageMapper.deleteBySenderUserId(userId);
        chatMessageMapper.deleteBySenderUserIdOrRecipientUserId(userId, userId);
        activityDonationMapper.deleteByStudentUserId(userId);

        reportMapper.deleteByReporterUserIdOrReportedUserUserId(userId, userId);

        List<com.campus.share.entity.Activity> teachingActivities = activityMapper.findByTeacherUserIdOrderByCreatedAtDesc(userId);
        for (com.campus.share.entity.Activity activity : teachingActivities) {
            activityMapper.deleteActivityItemByActivityId(activity.getActivityId());
            activityMapper.deleteById(activity.getActivityId());
        }

        notificationMapper.deleteByRecipientUserId(userId);
    }

    private void cleanupItemRelatedData(Item item) {
        Long itemId = item.getItemId();
        List<Long> relatedClaimIds = claimMapper.findByItemItemIdOrderByCreatedAtDesc(itemId).stream()
                .map(Claim::getClaimId)
                .toList();

        detachItemFromActivities(itemId);
        if (!relatedClaimIds.isEmpty()) {
            notificationMapper.deleteByRelatedClaimIdIn(relatedClaimIds);
        }
        claimMapper.deleteByItemItemId(itemId);
        itemMessageMapper.deleteByItemItemId(itemId);
        chatMessageMapper.deleteByItemItemId(itemId);
        reportMapper.deleteByReportedItemItemId(itemId);
        notificationMapper.deleteByRelatedItemId(itemId);
        fileStorageService.deleteByUrl(item.getImageUrl());
        itemMapper.deleteById(itemId);
    }

    private boolean hasRelatedRecords(Long userId) {
        return itemMapper.existsByDonorUserId(userId)
                || claimMapper.existsByRequesterUserId(userId)
                || claimMapper.existsByItemDonorUserId(userId)
                || itemMessageMapper.existsBySenderUserId(userId)
                || chatMessageMapper.existsBySenderUserIdOrRecipientUserId(userId, userId)
                || notificationMapper.existsByRecipientUserId(userId)
                || reportMapper.existsByReporterUserId(userId)
                || reportMapper.existsByReportedUserUserId(userId)
                || activityMapper.existsByTeacherUserId(userId);
    }

    private boolean hasRelatedRecordsForItem(Long itemId) {
        return claimMapper.existsByItemItemId(itemId)
                || itemMessageMapper.existsByItemItemId(itemId)
                || chatMessageMapper.existsByItemItemId(itemId)
                || reportMapper.existsByReportedItemItemId(itemId)
                || notificationMapper.existsByRelatedItemId(itemId);
    }

    private void detachItemFromActivities(Long itemId) {
        List<com.campus.share.entity.Activity> activities = activityMapper.findByItemsItemId(itemId);
        if (activities.isEmpty()) {
            return;
        }
        activityMapper.deleteActivityItemByItemId(itemId);
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private boolean isFixedAdmin(User user) {
        String fixedAccount = normalize(adminAccountProperties.getAccount());
        if (fixedAccount == null || user == null) {
            return false;
        }
        return fixedAccount.equals(normalize(user.getStudentNo()))
                || fixedAccount.equals(normalize(user.getPhoneNumber()))
                || fixedAccount.equals(normalize(user.getLoginAccount()));
    }

    private String normalizeCategoryName(String value) {
        String normalized = normalize(value);
        if (normalized == null) {
            throw new ApiException("分类名称不能为空");
        }
        return normalized;
    }

    private void ensureCategoryExists(String categoryName) {
        if (!itemCategoryMapper.existsByCategoryName(categoryName)) {
            throw new ApiException("分类不存在，请选择有效分类");
        }
    }

    private AdminUserResponse toAdminUserResponse(User user) {
        return AdminUserResponse.builder()
                .userId(user.getUserId())
                .phoneNumber(user.getPhoneNumber())
                .studentNo(user.getStudentNo())
                .fullName(user.getFullName())
                .role(user.getUserRole())
                .enabled(user.isEnabled())
                .reputationScore(user.getReputationScore())
                .verificationStatus(user.getVerificationStatus())
                .verificationInfo(user.getVerificationInfo())
                .verificationRejectReason(user.getVerificationRejectReason())
                .verificationSubmittedAt(user.getVerificationSubmittedAt())
                .verificationReviewedAt(user.getVerificationReviewedAt())
                .registeredAt(user.getRegisteredAt())
                .build();
    }

    private ItemResponse toItemResponse(Item item) {
        return ItemResponse.builder()
                .itemId(item.getItemId())
                .donorId(item.getDonor() != null ? item.getDonor().getUserId() : item.getDonorId())
                .donorName(item.getDonor() != null ? item.getDonor().getFullName() : null)
                .donorRole(item.getDonor() != null ? item.getDonor().getUserRole() : null)
                .itemName(item.getItemName())
                .category(item.getCategory())
                .itemDescription(item.getItemDescription())
                .imageUrl(item.getImageUrl())
                .pickupLocation(item.getPickupLocation())
                .itemStatus(item.getItemStatus())
                .approvalStatus(item.getApprovalStatus())
                .createdAt(item.getCreatedAt())
                .build();
    }

    private ItemMessageResponse toMessageResponse(ItemMessage message) {
        return ItemMessageResponse.builder()
                .messageId(message.getMessageId())
                .itemId(message.getItem().getItemId())
                .senderUserId(message.getSender().getUserId())
                .senderName(message.getSender().getFullName())
                .messageContent(message.getMessageContent())
                .createdAt(message.getCreatedAt())
                .build();
    }

    private ItemCategoryResponse toCategoryResponse(ItemCategory category) {
        return ItemCategoryResponse.builder()
                .categoryId(category.getCategoryId())
                .categoryName(category.getCategoryName())
                .itemCount(itemMapper.countByCategory(category.getCategoryName()))
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }
}
