package com.gym.model;

import lombok.Data;

@Data
public class Statistics {
    private Double occupancyRate;
    private Double noShowRate;
    private Double averageCoachRating;
    private Integer totalCourses;
    private Integer totalBookings;
    private Integer totalNoShows;

    public Statistics() {
        this.occupancyRate = 0.0;
        this.noShowRate = 0.0;
        this.averageCoachRating = 0.0;
        this.totalCourses = 0;
        this.totalBookings = 0;
        this.totalNoShows = 0;
    }
}
