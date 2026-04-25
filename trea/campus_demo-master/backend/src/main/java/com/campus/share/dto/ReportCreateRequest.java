package com.campus.share.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportCreateRequest {

    private Long reportedUserId;

    private Long reportedItemId;

    @NotBlank
    @Size(max = 1000)
    private String reportReason;
}
