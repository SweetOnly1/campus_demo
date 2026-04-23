package com.campus.share.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClaimCreateRequest {

    @NotNull
    private Long requesterId;

    @Size(max = 300)
    private String requestNote;
}
