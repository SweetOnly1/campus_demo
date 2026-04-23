package com.campus.share.dto;

import com.campus.share.entity.UserRole;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminUserUpdateRequest {

    @NotBlank
    @Size(max = 64)
    private String fullName;

    @NotNull
    private UserRole role;

    @NotNull
    private Boolean enabled;

    @NotNull
    @Min(0)
    @Max(100)
    private Integer reputationScore;
}
