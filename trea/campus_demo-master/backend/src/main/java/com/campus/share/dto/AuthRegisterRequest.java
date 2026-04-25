package com.campus.share.dto;

import com.campus.share.entity.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthRegisterRequest {

    @Size(max = 20)
    private String phoneNumber;

    @Size(max = 32)
    private String studentNo;

    @NotBlank
    @Size(max = 64)
    private String fullName;

    @NotBlank
    @Size(min = 6, max = 30)
    @Pattern(regexp = "^[A-Za-z0-9@#$%^&+=._-]+$")
    private String password;

    @NotBlank
    @Size(max = 500)
    private String verificationInfo;

    private UserRole role;
}
