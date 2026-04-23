package com.campus.share.service;

import com.campus.share.dto.ItemCreateRequest;
import com.campus.share.dto.ItemResponse;
import com.campus.share.dto.PageResponse;
import com.campus.share.entity.Claim;
import com.campus.share.entity.Item;
import com.campus.share.entity.ItemApprovalStatus;
import com.campus.share.entity.ItemStatus;
import com.campus.share.entity.User;
import com.campus.share.exception.ApiException;
import com.campus.share.mapper.ActivityMapper;
import com.campus.share.mapper.ChatMessageMapper;
import com.campus.share.mapper.ClaimMapper;
import com.campus.share.mapper.ItemCategoryMapper;
import com.campus.share.mapper.ItemMapper;
import com.campus.share.mapper.ItemMessageMapper;
import com.campus.share.mapper.NotificationMapper;
import com.campus.share.mapper.ReportMapper;
import com.campus.share.mapper.UserMapper;
import com.campus.share.service.storage.FileStorageService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemMapper itemMapper;
    private final ItemCategoryMapper itemCategoryMapper;
    private final UserMapper userMapper;
    private final ClaimMapper claimMapper;
    private final ActivityMapper activityMapper;
    private final ItemMessageMapper itemMessageMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final ReportMapper reportMapper;
    private final NotificationMapper notificationMapper;
    private final FileStorageService fileStorageService;

    @Value("${app.item.approval-required:true}")
    private boolean approvalRequired;

    @Transactional
    public ItemResponse create(Long donorId, ItemCreateRequest request, MultipartFile imageFile) {
        User donor = userMapper.findById(donorId);
        if (donor == null) {
            throw new ApiException("Donor not found");
        }
        String category = request.getCategory().trim();
        ensureCategoryExists(category);

        Item item = new Item();
        item.setDonorId(donorId);
        item.setDonor(donor);
        item.setItemName(request.getItemName().trim());
        item.setCategory(category);
        item.setItemDescription(request.getItemDescription().trim());
        item.setImageUrl(fileStorageService.storeImage(imageFile));
        item.setPickupLocation(request.getPickupLocation().trim());
        item.setItemStatus(ItemStatus.AVAILABLE);
        item.setApprovalStatus(approvalRequired ? ItemApprovalStatus.PENDING_APPROVAL : ItemApprovalStatus.APPROVED);

        itemMapper.insert(item);
        item.setDonor(donor);
        return toResponse(item);
    }

    @Transactional(readOnly = true)
    public PageResponse<ItemResponse> listAvailable(
            String keyword,
            String category,
            LocalDate startDate,
            LocalDate endDate,
            String sortBy,
            String sortDirection,
            int page,
            int size) {
        String safeKeyword = normalize(keyword);
        String safeCategory = normalize(category);
        LocalDateTime createdAfter = startDate == null ? null : startDate.atStartOfDay();
        LocalDateTime createdBefore = endDate == null ? null : endDate.plusDays(1).atStartOfDay().minusNanos(1);

        String safeSortBy = resolveSortField(sortBy);
        int safeSize = Math.min(Math.max(size, 1), 50);
        int offset = Math.max(page, 0) * safeSize;

        long totalElements = itemMapper.findAvailableByFiltersCount(
                ItemStatus.AVAILABLE, ItemApprovalStatus.APPROVED,
                safeKeyword, safeCategory, createdAfter, createdBefore);

        List<Item> items = itemMapper.findAvailableByFilters(
                ItemStatus.AVAILABLE, ItemApprovalStatus.APPROVED,
                safeKeyword, safeCategory, createdAfter, createdBefore,
                safeSortBy, sortDirection, offset, safeSize);

        List<ItemResponse> content = items.stream().map(this::toResponse).toList();
        int totalPages = (int) Math.ceil((double) totalElements / safeSize);
        return new PageResponse<>(content, Math.max(page, 0), safeSize, totalElements, totalPages);
    }

    @Transactional(readOnly = true)
    public List<ItemResponse> listMine(Long donorId) {
        if (!userMapper.existsById(donorId)) {
            throw new ApiException("User not found");
        }
        return itemMapper.findByDonorUserIdOrderByCreatedAtDesc(donorId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ItemResponse getPublicById(Long itemId) {
        Item item = itemMapper.findById(itemId);
        if (item == null) {
            throw new ApiException("Item not found");
        }
        if (item.getApprovalStatus() != ItemApprovalStatus.APPROVED) {
            throw new ApiException("Item is not approved");
        }
        return toResponse(item);
    }

    @Transactional(readOnly = true)
    public Item findById(Long itemId) {
        Item item = itemMapper.findById(itemId);
        if (item == null) {
            throw new ApiException("Item not found");
        }
        return item;
    }

    @Transactional
    public ItemResponse updateMine(Long itemId, Long donorId, ItemCreateRequest request, MultipartFile imageFile) {
        Item item = itemMapper.findByItemIdAndDonorUserId(itemId, donorId);
        if (item == null) {
            throw new ApiException("Item not found or not owned by current user");
        }
        String category = request.getCategory().trim();
        ensureCategoryExists(category);
        item.setItemName(request.getItemName().trim());
        item.setCategory(category);
        item.setItemDescription(request.getItemDescription().trim());
        item.setPickupLocation(request.getPickupLocation().trim());

        if (imageFile != null && !imageFile.isEmpty()) {
            String oldImageUrl = item.getImageUrl();
            item.setImageUrl(fileStorageService.storeImage(imageFile));
            fileStorageService.deleteByUrl(oldImageUrl);
        }

        if (approvalRequired) {
            item.setApprovalStatus(ItemApprovalStatus.PENDING_APPROVAL);
        }

        itemMapper.update(item);
        return toResponse(item);
    }

    @Transactional
    public void deleteMine(Long itemId, Long donorId) {
        Item item = itemMapper.findByItemIdAndDonorUserId(itemId, donorId);
        if (item == null) {
            throw new ApiException("Item not found or not owned by current user");
        }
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

    @Transactional
    public ItemResponse offShelfMine(Long itemId, Long donorId) {
        Item item = itemMapper.findByItemIdAndDonorUserId(itemId, donorId);
        if (item == null) {
            throw new ApiException("Item not found or not owned by current user");
        }
        if (item.getItemStatus() == ItemStatus.DONATED) {
            throw new ApiException("Donated item cannot be off-shelved");
        }
        if (item.getItemStatus() == ItemStatus.OFF_SHELF) {
            return toResponse(item);
        }
        if (item.getItemStatus() != ItemStatus.AVAILABLE) {
            throw new ApiException("Only available items can be off-shelved");
        }
        item.setItemStatus(ItemStatus.OFF_SHELF);
        itemMapper.update(item);
        return toResponse(item);
    }

    @Transactional
    public ItemResponse approveItem(Long itemId) {
        Item item = itemMapper.findById(itemId);
        if (item == null) {
            throw new ApiException("Item not found");
        }
        item.setApprovalStatus(ItemApprovalStatus.APPROVED);
        itemMapper.update(item);
        return toResponse(item);
    }

    @Transactional
    public void save(Item item) {
        if (item.getItemId() == null) {
            itemMapper.insert(item);
        } else {
            itemMapper.update(item);
        }
    }

    private void detachItemFromActivities(Long itemId) {
        List<com.campus.share.entity.Activity> activities = activityMapper.findByItemsItemId(itemId);
        if (activities.isEmpty()) {
            return;
        }
        for (com.campus.share.entity.Activity activity : activities) {
            activityMapper.deleteActivityItemByItemId(itemId);
            activity.getItems().removeIf(activityItem -> itemId.equals(activityItem.getItemId()));
        }
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private String resolveSortField(String sortBy) {
        if ("itemName".equals(sortBy)) {
            return "itemName";
        }
        if ("category".equals(sortBy)) {
            return "category";
        }
        return "createdAt";
    }

    private void ensureCategoryExists(String categoryName) {
        if (!itemCategoryMapper.existsByCategoryName(categoryName)) {
            throw new ApiException("Category does not exist, please choose a valid category");
        }
    }

    private ItemResponse toResponse(Item item) {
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

    public List<String> listCategories() {
        return itemMapper.findDistinctCategories();
    }

    public List<String> searchItemNames(String keyword) {
        return itemMapper.findDistinctItemNames(keyword);
    }
}
