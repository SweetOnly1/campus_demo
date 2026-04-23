package com.campus.share.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ActivityResponse {

    private Long activityId;
    private String title;
    private String activityDescription;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long teacherId;
    private String teacherName;
    private List<Long> itemIds;
    private Long donationCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
