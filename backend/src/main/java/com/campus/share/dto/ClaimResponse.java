package com.campus.share.dto;

import com.campus.share.entity.ClaimStatus;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ClaimResponse {

    private Long claimId;
    private Long itemId;
    private String itemName;
    private Long requesterId;
    private String requesterName;
    private Long donorId;
    private String donorName;
    private String requestNote;
    private ClaimStatus claimStatus;
    private LocalDateTime createdAt;
    private String imageUrl;
}
