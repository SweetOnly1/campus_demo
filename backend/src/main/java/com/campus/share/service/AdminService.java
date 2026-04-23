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
import com.campus.share.repository.ActivityDonationRepository;
import com.campus.share.repository.ActivityRepository;
import com.campus.share.repository.ChatMessageRepository;
import com.campus.share.repository.ClaimRepository;
import com.campus.share.repository.ItemCategoryRepository;
import com.campus.share.repository.ItemMessageRepository;
import com.campus.share.repository.ItemRepository;
import com.campus.share.repository.NotificationRepository;
import com.campus.share.repository.ReportRepository;
import com.campus.share.repository.RevokedTokenRepository;
import com.campus.share.repository.UserRepository;
import com.campus.share.service.storage.FileStorageService;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminAccountProperties adminAccountProperties;
    private final UserRepository userRepository;
    private final ItemCategoryRepository itemCategoryRepository;
    private final ItemRepository itemRepository;
    private final ItemMessageRepository itemMessageRepository;
    private final ClaimRepository claimRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final NotificationRepository notificationRepository;
    private final RevokedTokenRepository revokedTokenRepository;
    private final ActivityRepository activityRepository;
    private final ActivityDonationRepository activityDonationRepository;
    private final ReportRepository reportRepository;
    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public PageResponse<AdminUserResponse> searchUsers(
            String keyword, UserRole role, Boolean enabled, int page, int size) {
        String safeKeyword = normalize(keyword);
        Page<User> userPage = userRepository.searchForAdmin(
                safeKeyword,
                role,
                enabled,
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50))
        );
        List<AdminUserResponse> content = userPage.getContent().stream().map(this::toAdminUserResponse).toList();
        return new PageResponse<>(content, userPage.getNumber(), userPage.getSize(),
                userPage.getTotalElements(), userPage.getTotalPages());
    }

    @Transactional
    public AdminUserResponse setUserEnabled(Long userId, boolean enabled, Long currentAdminId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ApiException("用户不存在"));
        if (isFixedAdmin(user) && !enabled) {
            throw new ApiException("固定管理员账号不可禁用");
        }
        if (userId.equals(currentAdminId) && !enabled) {
            throw new ApiException("不能禁用当前登录账号");
        }
        user.setEnabled(enabled);
        User saved = userRepository.save(user);
        return toAdminUserResponse(saved);
    }

    @Transactional
    public void deleteUser(Long userId, Long currentAdminId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ApiException("用户不存在"));
        if (isFixedAdmin(user)) {
            throw new ApiException("固定管理员账号不可删除");
        }
        if (userId.equals(currentAdminId)) {
            throw new ApiException("不能删除当前登录账号");
        }
        cleanupUserRelatedData(userId);
        revokedTokenRepository.deleteByUserId(userId);
        userRepository.delete(user);
    }

    @Transactional
    public AdminUserResponse updateUser(Long userId, Long currentAdminId, AdminUserUpdateRequest request) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ApiException("用户不存在"));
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
        return toAdminUserResponse(userRepository.save(user));
    }

    @Transactional
    public AdminUserResponse reviewUserVerification(Long userId, AdminUserVerificationRequest request) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ApiException("用户不存在"));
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
        return toAdminUserResponse(userRepository.save(user));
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
        Page<Item> itemPage = itemRepository.searchForAdmin(
                normalize(keyword),
                normalize(category),
                itemStatus,
                approvalStatus,
                createdAfter,
                createdBefore,
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50))
        );
        List<ItemResponse> content = itemPage.getContent().stream().map(this::toItemResponse).toList();
        return new PageResponse<>(content, itemPage.getNumber(), itemPage.getSize(),
                itemPage.getTotalElements(), itemPage.getTotalPages());
    }

    @Transactional
    public ItemResponse createItem(ItemCreateRequest request, MultipartFile imageFile, Long donorUserId, Long currentAdminId) {
        Long targetDonorId = donorUserId != null ? donorUserId : currentAdminId;
        User donor = userRepository.findById(targetDonorId).orElseThrow(() -> new ApiException("发布者用户不存在"));
        if (!donor.isEnabled()) {
            throw new ApiException("发布者用户已被禁用");
        }

        String category = request.getCategory().trim();
        ensureCategoryExists(category);

        Item item = new Item();
        item.setDonor(donor);
        item.setItemName(request.getItemName().trim());
        item.setCategory(category);
        item.setItemDescription(request.getItemDescription().trim());
        item.setPickupLocation(request.getPickupLocation().trim());
        item.setImageUrl(fileStorageService.storeImage(imageFile));
        item.setItemStatus(ItemStatus.AVAILABLE);
        // Admin-created items are directly approved.
        item.setApprovalStatus(ItemApprovalStatus.APPROVED);

        return toItemResponse(itemRepository.save(item));
    }

    @Transactional
    public ItemResponse approveItem(Long itemId) {
        Item item = itemRepository.findById(itemId).orElseThrow(() -> new ApiException("物品不存在"));
        item.setApprovalStatus(ItemApprovalStatus.APPROVED);
        return toItemResponse(itemRepository.save(item));
    }

    @Transactional
    public ItemResponse rejectItem(Long itemId) {
        Item item = itemRepository.findById(itemId).orElseThrow(() -> new ApiException("物品不存在"));
        item.setApprovalStatus(ItemApprovalStatus.REJECTED);
        if (item.getItemStatus() == ItemStatus.AVAILABLE) {
            item.setItemStatus(ItemStatus.OFF_SHELF);
        }
        return toItemResponse(itemRepository.save(item));
    }

    @Transactional
    public ItemResponse forceOffShelfItem(Long itemId) {
        Item item = itemRepository.findById(itemId).orElseThrow(() -> new ApiException("物品不存在"));
        if (item.getItemStatus() != ItemStatus.OFF_SHELF) {
            item.setItemStatus(ItemStatus.OFF_SHELF);
        }
        return toItemResponse(itemRepository.save(item));
    }

    @Transactional
    public ItemResponse restoreItem(Long itemId) {
        Item item = itemRepository.findById(itemId).orElseThrow(() -> new ApiException("物品不存在"));
        if (item.getApprovalStatus() != ItemApprovalStatus.APPROVED) {
            throw new ApiException("仅已通过审核的物品可恢复上架");
        }
        if (item.getItemStatus() != ItemStatus.OFF_SHELF) {
            throw new ApiException("仅已下架物品可恢复");
        }
        item.setItemStatus(ItemStatus.AVAILABLE);
        return toItemResponse(itemRepository.save(item));
    }

    @Transactional
    public void deleteItem(Long itemId) {
        Item item = itemRepository.findById(itemId).orElseThrow(() -> new ApiException("物品不存在"));
        if (hasRelatedRecordsForItem(itemId)) {
            throw new ApiException("物品存在关联业务数据，无法删除");
        }
        detachItemFromActivities(itemId);
        itemRepository.delete(item);
    }

    @Transactional
    public ItemResponse updateItem(Long itemId, AdminItemUpdateRequest request) {
        Item item = itemRepository.findById(itemId).orElseThrow(() -> new ApiException("物品不存在"));
        String nextCategory = request.getCategory().trim();
        ensureCategoryExists(nextCategory);

        item.setItemName(request.getItemName().trim());
        item.setCategory(nextCategory);
        item.setItemDescription(request.getItemDescription().trim());
        item.setPickupLocation(request.getPickupLocation().trim());
        item.setItemStatus(request.getItemStatus());
        item.setApprovalStatus(request.getApprovalStatus());
        return toItemResponse(itemRepository.save(item));
    }

    @Transactional
    public ItemResponse updateItemImage(Long itemId, org.springframework.web.multipart.MultipartFile imageFile) {
        if (imageFile == null || imageFile.isEmpty()) {
            throw new ApiException("请上传图片文件");
        }
        Item item = itemRepository.findById(itemId).orElseThrow(() -> new ApiException("物品不存在"));
        String oldImageUrl = item.getImageUrl();
        String newImageUrl = fileStorageService.storeImage(imageFile);
        item.setImageUrl(newImageUrl);
        Item saved = itemRepository.save(item);
        fileStorageService.deleteByUrl(oldImageUrl);
        return toItemResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ItemCategoryResponse> listCategories() {
        return itemCategoryRepository.findAll().stream()
                .sorted(Comparator.comparing(ItemCategory::getCategoryName, String.CASE_INSENSITIVE_ORDER))
                .map(this::toCategoryResponse)
                .toList();
    }

    @Transactional
    public ItemCategoryResponse createCategory(ItemCategoryUpsertRequest request) {
        String name = normalizeCategoryName(request.getCategoryName());
        if (itemCategoryRepository.existsByCategoryName(name)) {
            throw new ApiException("分类已存在");
        }
        ItemCategory category = new ItemCategory();
        category.setCategoryName(name);
        return toCategoryResponse(itemCategoryRepository.save(category));
    }

    @Transactional
    public ItemCategoryResponse updateCategory(Long categoryId, ItemCategoryUpsertRequest request) {
        ItemCategory category = itemCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new ApiException("分类不存在"));
        String nextName = normalizeCategoryName(request.getCategoryName());
        String previousName = category.getCategoryName();

        if (!previousName.equals(nextName) && itemCategoryRepository.existsByCategoryName(nextName)) {
            throw new ApiException("分类名称已存在");
        }

        if (!previousName.equals(nextName)) {
            itemRepository.bulkRenameCategory(previousName, nextName);
            category.setCategoryName(nextName);
        }
        return toCategoryResponse(itemCategoryRepository.save(category));
    }

    @Transactional
    public void deleteCategory(Long categoryId) {
        ItemCategory category = itemCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new ApiException("分类不存在"));
        if (itemRepository.countByCategory(category.getCategoryName()) > 0) {
            throw new ApiException("分类已被物品使用，无法删除");
        }
        itemCategoryRepository.delete(category);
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
        Page<ItemMessage> messagePage = itemMessageRepository.searchForAdmin(
                normalize(keyword),
                itemId,
                senderUserId,
                createdAfter,
                createdBefore,
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50))
        );
        List<ItemMessageResponse> content = messagePage.getContent().stream().map(this::toMessageResponse).toList();
        return new PageResponse<>(content, messagePage.getNumber(), messagePage.getSize(),
                messagePage.getTotalElements(), messagePage.getTotalPages());
    }

    @Transactional
    public void deleteItemMessage(Long messageId) {
        ItemMessage message = itemMessageRepository.findById(messageId)
                .orElseThrow(() -> new ApiException("留言不存在"));
        itemMessageRepository.delete(message);
    }

    private void cleanupUserRelatedData(Long userId) {
        List<Long> requesterClaimIds = claimRepository.findByRequesterUserIdOrderByCreatedAtDesc(userId).stream()
                .map(Claim::getClaimId)
                .toList();

        List<Item> ownedItems = itemRepository.findByDonorUserIdOrderByCreatedAtDesc(userId);
        for (Item ownedItem : ownedItems) {
            cleanupItemRelatedData(ownedItem);
        }

        if (!requesterClaimIds.isEmpty()) {
            notificationRepository.deleteByRelatedClaimIdIn(requesterClaimIds);
        }
        claimRepository.deleteByRequesterUserId(userId);

        itemMessageRepository.deleteBySenderUserId(userId);
        chatMessageRepository.deleteBySenderUserIdOrRecipientUserId(userId, userId);
        activityDonationRepository.deleteByStudentUserId(userId);

        reportRepository.deleteByReporterUserIdOrReportedUserUserId(userId, userId);

        List<com.campus.share.entity.Activity> teachingActivities = activityRepository.findByTeacherUserIdOrderByCreatedAtDesc(userId);
        if (!teachingActivities.isEmpty()) {
            activityRepository.deleteAll(teachingActivities);
        }

        notificationRepository.deleteByRecipientUserId(userId);
    }

    private void cleanupItemRelatedData(Item item) {
        Long itemId = item.getItemId();
        List<Long> relatedClaimIds = claimRepository.findByItemItemIdOrderByCreatedAtDesc(itemId).stream()
                .map(Claim::getClaimId)
                .toList();

        detachItemFromActivities(itemId);
        if (!relatedClaimIds.isEmpty()) {
            notificationRepository.deleteByRelatedClaimIdIn(relatedClaimIds);
        }
        claimRepository.deleteByItemItemId(itemId);
        itemMessageRepository.deleteByItemItemId(itemId);
        chatMessageRepository.deleteByItemItemId(itemId);
        reportRepository.deleteByReportedItemItemId(itemId);
        notificationRepository.deleteByRelatedItemId(itemId);
        fileStorageService.deleteByUrl(item.getImageUrl());
        itemRepository.delete(item);
    }

    private boolean hasRelatedRecords(Long userId) {
        return itemRepository.existsByDonorUserId(userId)
                || claimRepository.existsByRequesterUserId(userId)
                || claimRepository.existsByItemDonorUserId(userId)
                || itemMessageRepository.existsBySenderUserId(userId)
                || chatMessageRepository.existsBySenderUserIdOrRecipientUserId(userId, userId)
                || notificationRepository.existsByRecipientUserId(userId)
                || reportRepository.existsByReporterUserId(userId)
                || reportRepository.existsByReportedUserUserId(userId)
                || activityRepository.existsByTeacherUserId(userId);
    }

    private boolean hasRelatedRecordsForItem(Long itemId) {
        return claimRepository.existsByItemItemId(itemId)
                || itemMessageRepository.existsByItemItemId(itemId)
                || chatMessageRepository.existsByItemItemId(itemId)
                || reportRepository.existsByReportedItemItemId(itemId)
                || notificationRepository.existsByRelatedItemId(itemId);
    }

    private void detachItemFromActivities(Long itemId) {
        List<com.campus.share.entity.Activity> activities = activityRepository.findByItemsItemId(itemId);
        if (activities.isEmpty()) {
            return;
        }
        for (com.campus.share.entity.Activity activity : activities) {
            activity.getItems().removeIf(item -> itemId.equals(item.getItemId()));
        }
        activityRepository.saveAll(activities);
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
        if (!itemCategoryRepository.existsByCategoryName(categoryName)) {
            throw new ApiException("分类不存在，请先创建分类");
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
                .donorId(item.getDonor().getUserId())
                .donorName(item.getDonor().getFullName())
                .donorRole(item.getDonor().getUserRole())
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
                .itemCount(itemRepository.countByCategory(category.getCategoryName()))
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }
}
