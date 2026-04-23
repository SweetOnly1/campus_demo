package com.campus.share.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActivityDonationCreateRequest {

    @NotBlank
    @Size(max = 150)
    private String donationItemName;

    @NotBlank
    @Size(max = 1000)
    private String donationDescription;

    @Size(max = 120)
    private String contactInfo;
}
