package com.campus.share.dto;

import com.campus.share.entity.ItemApprovalStatus;
import com.campus.share.entity.ItemStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminItemUpdateRequest {

    @NotBlank
    @Size(max = 120)
    private String itemName;

    @NotBlank
    @Size(max = 50)
    private String category;

    @NotBlank
    @Size(max = 1000)
    private String itemDescription;

    @NotBlank
    @Size(max = 120)
    private String pickupLocation;

    @NotNull
    private ItemStatus itemStatus;

    @NotNull
    private ItemApprovalStatus approvalStatus;
}
