package com.gym.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Course {
    private String id;
    private String name;
    private String coachId;
    private String coachName;
    private String venue;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer maxCapacity;
    private Integer currentBookings;
    private Integer waitlistCount;
    private String status;
    private LocalDateTime createdAt;

    public Course() {
        this.createdAt = LocalDateTime.now();
        this.currentBookings = 0;
        this.waitlistCount = 0;
        this.status = "SCHEDULED";
    }
}
