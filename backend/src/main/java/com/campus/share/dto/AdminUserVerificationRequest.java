package com.campus.share.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminUserVerificationRequest {

    @NotNull
    private Boolean approved;

    @Size(max = 500)
    private String rejectReason;
}
