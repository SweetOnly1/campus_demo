package com.campus.share.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserPasswordUpdateRequest {

    @NotBlank
    @Size(min = 6, max = 30)
    private String currentPassword;

    @NotBlank
    @Size(min = 6, max = 30)
    @Pattern(regexp = "^[A-Za-z0-9@#$%^&+=._-]+$")
    private String newPassword;

    @NotBlank
    @Size(min = 6, max = 30)
    private String confirmPassword;
}
