package com.gym.model;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Coach {
    private String id;
    private String name;
    private String phone;
    private String specialty;
    private Double rating;
    private Integer totalCourses;
    private Integer totalRatings;
    private Boolean isAvailable;
    private LocalDateTime createdAt;
    private List<String> leaveDates;

    public Coach() {
        this.createdAt = LocalDateTime.now();
        this.isAvailable = true;
        this.rating = 5.0;
        this.totalCourses = 0;
        this.totalRatings = 0;
        this.leaveDates = new ArrayList<>();
    }
}
