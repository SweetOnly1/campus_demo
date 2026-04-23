package com.campus.share.dto;

import com.campus.share.entity.ActivityDonationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActivityDonationStatusUpdateRequest {

    @NotNull
    private ActivityDonationStatus status;
}
