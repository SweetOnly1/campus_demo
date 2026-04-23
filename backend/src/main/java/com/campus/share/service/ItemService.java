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
import com.campus.share.repository.ActivityRepository;
import com.campus.share.repository.ChatMessageRepository;
import com.campus.share.repository.ClaimRepository;
import com.campus.share.repository.ItemCategoryRepository;
import com.campus.share.repository.ItemMessageRepository;
import com.campus.share.repository.ItemRepository;
import com.campus.share.repository.NotificationRepository;
import com.campus.share.repository.ReportRepository;
import com.campus.share.repository.UserRepository;
import com.campus.share.service.storage.FileStorageService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;
    private final ItemCategoryRepository itemCategoryRepository;
    private final UserRepository userRepository;
    private final ClaimRepository claimRepository;
    private final ActivityRepository activityRepository;
    private final ItemMessageRepository itemMessageRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ReportRepository reportRepository;
    private final NotificationRepository notificationRepository;
    private final FileStorageService fileStorageService;

    @Value("${app.item.approval-required:true}")
    private boolean approvalRequired;

    @Transactional
    public ItemResponse create(Long donorId, ItemCreateRequest request, MultipartFile imageFile) {
        User donor = userRepository.findById(donorId)
                .orElseThrow(() -> new ApiException("Donor not found"));
        String category = request.getCategory().trim();
        ensureCategoryExists(category);

        Item item = new Item();
        item.setDonor(donor);
        item.setItemName(request.getItemName().trim());
        item.setCategory(category);
        item.setItemDescription(request.getItemDescription().trim());
        item.setImageUrl(fileStorageService.storeImage(imageFile));
        item.setPickupLocation(request.getPickupLocation().trim());
        item.setItemStatus(ItemStatus.AVAILABLE);
        item.setApprovalStatus(approvalRequired ? ItemApprovalStatus.PENDING_APPROVAL : ItemApprovalStatus.APPROVED);

        return toResponse(itemRepository.save(item));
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

        Sort.Direction direction = "asc".equalsIgnoreCase(sortDirection) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String safeSortBy = resolveSortField(sortBy);

        Page<Item> itemPage = itemRepository.findAvailableByFilters(
                ItemStatus.AVAILABLE,
                ItemApprovalStatus.APPROVED,
                safeKeyword,
                safeCategory,
                createdAfter,
                createdBefore,
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by(direction, safeSortBy))
        );

        List<ItemResponse> content = itemPage.getContent().stream().map(this::toResponse).toList();
        return new PageResponse<>(content, itemPage.getNumber(), itemPage.getSize(),
                itemPage.getTotalElements(), itemPage.getTotalPages());
    }

    @Transactional(readOnly = true)
    public List<ItemResponse> listMine(Long donorId) {
        if (!userRepository.existsById(donorId)) {
            throw new ApiException("User not found");
        }
        return itemRepository.findByDonorUserIdOrderByCreatedAtDesc(donorId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ItemResponse getPublicById(Long itemId) {
        Item item = itemRepository.findById(itemId).orElseThrow(() -> new ApiException("Item not found"));
        if (item.getApprovalStatus() != ItemApprovalStatus.APPROVED) {
            throw new ApiException("Item is not approved");
        }
        return toResponse(item);
    }

    @Transactional(readOnly = true)
    public Item findById(Long itemId) {
        return itemRepository.findById(itemId).orElseThrow(() -> new ApiException("Item not found"));
    }

    @Transactional
    public ItemResponse updateMine(Long itemId, Long donorId, ItemCreateRequest request, MultipartFile imageFile) {
        Item item = itemRepository.findByItemIdAndDonorUserId(itemId, donorId)
                .orElseThrow(() -> new ApiException("Item not found or not owned by current user"));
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

        return toResponse(itemRepository.save(item));
    }

    @Transactional
    public void deleteMine(Long itemId, Long donorId) {
        Item item = itemRepository.findByItemIdAndDonorUserId(itemId, donorId)
                .orElseThrow(() -> new ApiException("Item not found or not owned by current user"));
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

    @Transactional
    public ItemResponse offShelfMine(Long itemId, Long donorId) {
        Item item = itemRepository.findByItemIdAndDonorUserId(itemId, donorId)
                .orElseThrow(() -> new ApiException("Item not found or not owned by current user"));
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
        return toResponse(itemRepository.save(item));
    }

    @Transactional
    public ItemResponse approveItem(Long itemId) {
        Item item = itemRepository.findById(itemId).orElseThrow(() -> new ApiException("Item not found"));
        item.setApprovalStatus(ItemApprovalStatus.APPROVED);
        return toResponse(itemRepository.save(item));
    }

    @Transactional
    public void save(Item item) {
        itemRepository.save(item);
    }

    private void detachItemFromActivities(Long itemId) {
        List<com.campus.share.entity.Activity> activities = activityRepository.findByItemsItemId(itemId);
        if (activities.isEmpty()) {
            return;
        }
        for (com.campus.share.entity.Activity activity : activities) {
            activity.getItems().removeIf(activityItem -> itemId.equals(activityItem.getItemId()));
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
        if (!itemCategoryRepository.existsByCategoryName(categoryName)) {
            throw new ApiException("Category does not exist, please choose a valid category");
        }
    }

    private ItemResponse toResponse(Item item) {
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
}
