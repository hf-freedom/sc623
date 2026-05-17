package com.gym.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Booking {
    private String id;
    private String courseId;
    private String courseName;
    private String memberId;
    private String memberName;
    private String status;
    private Boolean isCheckedIn;
    private LocalDateTime checkInTime;
    private LocalDateTime bookingTime;
    private LocalDateTime cancelTime;
    private Boolean isFromWaitlist;

    public Booking() {
        this.bookingTime = LocalDateTime.now();
        this.status = "CONFIRMED";
        this.isCheckedIn = false;
        this.isFromWaitlist = false;
    }
}
