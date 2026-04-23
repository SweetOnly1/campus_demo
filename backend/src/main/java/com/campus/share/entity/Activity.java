package com.campus.share.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Activity {

    private Long activityId;
    private String title;
    private String activityDescription;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long teacherId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private User teacher;
    private Set<Item> items = new HashSet<>();
}
