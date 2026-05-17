package com.gym.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WaitlistEntry {
    private String id;
    private String courseId;
    private String memberId;
    private String memberName;
    private Integer queuePosition;
    private LocalDateTime addedTime;
    private String status;

    public WaitlistEntry() {
        this.addedTime = LocalDateTime.now();
        this.status = "WAITING";
    }
}
