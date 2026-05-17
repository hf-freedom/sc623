package com.gym.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CheckInRecord {
    private String id;
    private String courseId;
    private String memberId;
    private String memberName;
    private String courseName;
    private Boolean isCheckedIn;
    private LocalDateTime checkInTime;
    private LocalDateTime createdAt;
    private String remarks;

    public CheckInRecord() {
        this.createdAt = LocalDateTime.now();
        this.isCheckedIn = false;
    }
}
