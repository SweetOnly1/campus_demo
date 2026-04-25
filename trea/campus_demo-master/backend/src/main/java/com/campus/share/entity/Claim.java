package com.campus.share.entity;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Claim {

    private Long claimId;
    private Long itemId;
    private Long requesterId;
    private String requestNote;
    private ClaimStatus claimStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Item item;
    private User requester;
}
