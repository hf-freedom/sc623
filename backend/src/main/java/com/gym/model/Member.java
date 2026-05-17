package com.gym.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Member {
    private String id;
    private String name;
    private String phone;
    private String level;
    private Integer remainingBookings;
    private Integer creditScore;
    private Integer totalNoShows;
    private LocalDateTime createdAt;

    public Member() {
        this.createdAt = LocalDateTime.now();
        this.creditScore = 100;
        this.totalNoShows = 0;
        this.remainingBookings = 10;
    }
}
