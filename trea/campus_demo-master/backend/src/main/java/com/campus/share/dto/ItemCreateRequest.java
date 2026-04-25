package com.campus.share.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ItemCreateRequest {

    @NotBlank
    @Size(max = 120)
    private String itemName;

    @NotBlank
    @Size(max = 50)
    private String category;

    @NotBlank
    @Size(max = 1000)
    private String itemDescription;

    @NotBlank
    @Size(max = 120)
    private String pickupLocation;
}
