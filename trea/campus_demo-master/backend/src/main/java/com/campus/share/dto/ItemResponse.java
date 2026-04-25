package com.campus.share.dto;

import com.campus.share.entity.ItemApprovalStatus;
import com.campus.share.entity.ItemStatus;
import com.campus.share.entity.UserRole;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ItemResponse {

    private Long itemId;
    private Long donorId;
    private String donorName;
    private UserRole donorRole;
    private String itemName;
    private String category;
    private String itemDescription;
    private String imageUrl;
    private String pickupLocation;
    private ItemStatus itemStatus;
    private ItemApprovalStatus approvalStatus;
    private LocalDateTime createdAt;
}
