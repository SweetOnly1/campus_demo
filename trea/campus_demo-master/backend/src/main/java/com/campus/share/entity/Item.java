package com.campus.share.entity;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Item {

    private Long itemId;
    private Long donorId;
    private String itemName;
    private String category;
    private String itemDescription;
    private String imageUrl;
    private String pickupLocation;
    private ItemStatus itemStatus;
    private ItemApprovalStatus approvalStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private User donor;
}
