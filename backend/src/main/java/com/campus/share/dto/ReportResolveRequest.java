package com.campus.share.dto;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportResolveRequest {

    @Size(max = 500)
    private String resolutionNote;

    @Min(0)
    @Max(100)
    private Integer deductPoints;
}
