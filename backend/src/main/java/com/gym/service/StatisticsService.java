package com.gym.service;

import com.gym.model.*;
import com.gym.store.DataStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class StatisticsService {

    public Statistics getStatistics() {
        Statistics stats = new Statistics();

        int totalCourses = DataStore.courses.size();
        stats.setTotalCourses(totalCourses);

        int totalBookings = DataStore.bookings.size();
        stats.setTotalBookings(totalBookings);

        int totalNoShows = DataStore.checkInRecords.values().stream()
                .filter(r -> !r.getIsCheckedIn())
                .mapToInt(r -> 1)
                .sum();
        stats.setTotalNoShows(totalNoShows);

        if (totalCourses > 0) {
            double totalCapacity = DataStore.courses.values().stream()
                    .mapToDouble(Course::getMaxCapacity)
                    .sum();
            double totalActual = DataStore.courses.values().stream()
                    .mapToDouble(Course::getCurrentBookings)
                    .sum();
            stats.setOccupancyRate(totalCapacity > 0 ? Math.round((totalActual / totalCapacity) * 10000) / 100.0 : 0);
        }

        if (totalBookings > 0) {
            stats.setNoShowRate(Math.round(((double) totalNoShows / totalBookings) * 10000) / 100.0);
        }

        List<Coach> coaches = new ArrayList<>(DataStore.coaches.values());
        if (!coaches.isEmpty()) {
            double avgRating = coaches.stream().mapToDouble(Coach::getRating).average().orElse(0);
            stats.setAverageCoachRating(Math.round(avgRating * 100) / 100.0);
        }

        return stats;
    }

    public List<CheckInRecord> getAllCheckInRecords() {
        return new ArrayList<>(DataStore.checkInRecords.values());
    }
}
