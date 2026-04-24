package com.campus.share.service;

import com.campus.share.dto.ClaimCreateRequest;
import com.campus.share.dto.ClaimResponse;
import com.campus.share.entity.Claim;
import com.campus.share.entity.ClaimStatus;
import com.campus.share.entity.Item;
import com.campus.share.entity.ItemApprovalStatus;
import com.campus.share.entity.ItemStatus;
import com.campus.share.entity.User;
import com.campus.share.exception.ApiException;
import com.campus.share.mapper.ClaimMapper;
import com.campus.share.mapper.UserMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClaimService {

    private final ClaimMapper claimMapper;
    private final ItemService itemService;
    private final UserMapper userMapper;
    private final NotificationService notificationService;

    @Transactional
    public ClaimResponse create(Long itemId, ClaimCreateRequest request) {
        if (request.getRequesterId() == null) {
            throw new ApiException("Requester is required");
        }
        return createByRequester(itemId, request.getRequesterId(), request.getRequestNote());
    }

    @Transactional
    public ClaimResponse createByRequester(Long itemId, Long requesterId, String requestNote) {
        Item item = itemService.findById(itemId);
        User requester = userMapper.findById(requesterId);
        if (requester == null) {
            throw new ApiException("Requester not found");
        }

        if (item.getDonor().getUserId().equals(requester.getUserId())) {
            throw new ApiException("You cannot claim your own item");
        }
        if (item.getItemStatus() != ItemStatus.AVAILABLE) {
            throw new ApiException("Item is not available");
        }
        if (item.getApprovalStatus() != ItemApprovalStatus.APPROVED) {
            throw new ApiException("Item is pending approval");
        }
        if (claimMapper.existsByItemItemIdAndRequesterUserIdAndClaimStatus(
                itemId, requester.getUserId(), ClaimStatus.PENDING)) {
            throw new ApiException("You already have a pending claim for this item");
        }

        Claim claim = new Claim();
        claim.setItemId(itemId);
        claim.setRequesterId(requesterId);
        claim.setItem(item);
        claim.setRequester(requester);
        claim.setRequestNote(requestNote == null ? "" : requestNote.trim());
        claim.setClaimStatus(ClaimStatus.PENDING);
        claimMapper.insert(claim);

        item.setItemStatus(ItemStatus.RESERVED);
        itemService.save(item);

        notificationService.createNotification(
                item.getDonor().getUserId(),
                "新的物品申请",
                requester.getFullName() + " 申请了你的物品：" + item.getItemName(),
                item.getItemId(),
                claim.getClaimId()
        );
        return toResponse(claim);
    }

    @Transactional(readOnly = true)
    public List<ClaimResponse> listMyClaims(Long requesterId) {
        if (!userMapper.existsById(requesterId)) {
            throw new ApiException("User not found");
        }
        return claimMapper.findByRequesterUserIdOrderByCreatedAtDesc(requesterId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ClaimResponse> listInbox(Long ownerId) {
        if (!userMapper.existsById(ownerId)) {
            throw new ApiException("User not found");
        }
        return claimMapper.findByItemDonorUserIdOrderByCreatedAtDesc(ownerId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ClaimResponse approve(Long claimId, Long ownerId) {
        Claim claim = claimMapper.findById(claimId);
        if (claim == null) {
            throw new ApiException("Claim not found");
        }
        validateOwner(claim, ownerId);

        if (claim.getClaimStatus() != ClaimStatus.PENDING) {
            throw new ApiException("Claim is not pending");
        }

        claim.setClaimStatus(ClaimStatus.APPROVED);
        claimMapper.update(claim);

        Item item = claim.getItem();
        item.setItemStatus(ItemStatus.DONATED);
        itemService.save(item);

        List<Claim> pendingClaims = claimMapper.findByItemItemIdAndClaimStatus(item.getItemId(), ClaimStatus.PENDING);
        for (Claim pending : pendingClaims) {
            if (!pending.getClaimId().equals(claimId)) {
                pending.setClaimStatus(ClaimStatus.REJECTED);
                claimMapper.update(pending);
                notificationService.createNotification(
                        pending.getRequester().getUserId(),
                        "申请结果更新",
                        "你申请的物品 " + item.getItemName() + " 已被其他同学优先获批",
                        item.getItemId(),
                        pending.getClaimId()
                );
            }
        }

        notificationService.createNotification(
                claim.getRequester().getUserId(),
                "申请已通过",
                "你申请的物品 " + item.getItemName() + " 已通过，尽快联系发布者领取",
                item.getItemId(),
                claim.getClaimId()
        );

        return toResponse(claim);
    }

    @Transactional
    public ClaimResponse reject(Long claimId, Long ownerId) {
        Claim claim = claimMapper.findById(claimId);
        if (claim == null) {
            throw new ApiException("Claim not found");
        }
        validateOwner(claim, ownerId);

        if (claim.getClaimStatus() != ClaimStatus.PENDING) {
            throw new ApiException("Claim is not pending");
        }

        claim.setClaimStatus(ClaimStatus.REJECTED);
        claimMapper.update(claim);

        boolean hasPending = !claimMapper.findByItemItemIdAndClaimStatus(
                claim.getItem().getItemId(), ClaimStatus.PENDING).isEmpty();
        if (!hasPending) {
            Item item = claim.getItem();
            item.setItemStatus(ItemStatus.AVAILABLE);
            itemService.save(item);
        }

        notificationService.createNotification(
                claim.getRequester().getUserId(),
                "申请被拒绝",
                "你申请的物品 " + claim.getItem().getItemName() + " 被发布者拒绝",
                claim.getItem().getItemId(),
                claim.getClaimId()
        );
        return toResponse(claim);
    }

    @Transactional
    public ClaimResponse cancel(Long claimId, Long requesterId) {
        Claim claim = claimMapper.findById(claimId);
        if (claim == null) {
            throw new ApiException("Claim not found");
        }
        if (!claim.getRequester().getUserId().equals(requesterId)) {
            throw new ApiException("Only requester can cancel this claim");
        }
        if (claim.getClaimStatus() != ClaimStatus.PENDING) {
            throw new ApiException("Only pending claims can be canceled");
        }

        claim.setClaimStatus(ClaimStatus.CANCELED);
        claimMapper.update(claim);

        boolean hasPending = !claimMapper.findByItemItemIdAndClaimStatus(
                claim.getItem().getItemId(), ClaimStatus.PENDING).isEmpty();
        if (!hasPending) {
            Item item = claim.getItem();
            item.setItemStatus(ItemStatus.AVAILABLE);
            itemService.save(item);
        }

        notificationService.createNotification(
                claim.getItem().getDonor().getUserId(),
                "申请已取消",
                claim.getRequester().getFullName() + " 取消了对物品 " + claim.getItem().getItemName() + " 的申请",
                claim.getItem().getItemId(),
                claim.getClaimId()
        );

        return toResponse(claim);
    }

    @Transactional(readOnly = true)
    public List<ClaimResponse> listItemApplications(Long itemId, Long currentUserId, boolean isAdmin) {
        Item item = itemService.findById(itemId);
        if (!isAdmin && !item.getDonor().getUserId().equals(currentUserId)) {
            throw new ApiException("Only owner or admin can view item applications");
        }
        return claimMapper.findByItemItemIdOrderByCreatedAtDesc(itemId).stream()
                .map(this::toResponse).toList();
    }

    private void validateOwner(Claim claim, Long ownerId) {
        if (!claim.getItem().getDonor().getUserId().equals(ownerId)) {
            throw new ApiException("Only item owner can operate this claim");
        }
    }

    private ClaimResponse toResponse(Claim claim) {
        return ClaimResponse.builder()
                .claimId(claim.getClaimId())
                .itemId(claim.getItem().getItemId())
                .itemName(claim.getItem().getItemName())
                .requesterId(claim.getRequester().getUserId())
                .requesterName(claim.getRequester().getFullName())
                .donorId(claim.getItem().getDonor().getUserId())
                .donorName(claim.getItem().getDonor().getFullName())
                .requestNote(claim.getRequestNote())
                .claimStatus(claim.getClaimStatus())
                .createdAt(claim.getCreatedAt())
                .imageUrl(claim.getItem() != null ? claim.getItem().getImageUrl() : null)
                .build();
    }
}
