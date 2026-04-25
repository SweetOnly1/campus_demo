package com.campus.share.dto;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ItemCategoryResponse {

    private Long categoryId;
    private String categoryName;
    private Long itemCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
