package com.gym.service;

import com.gym.model.*;
import com.gym.store.DataStore;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CoachService {

    public List<Coach> getAllCoaches() {
        return new ArrayList<>(DataStore.coaches.values());
    }

    public Result<Coach> createCoach(Coach coach) {
        coach.setId(DataStore.generateId());
        DataStore.coaches.put(coach.getId(), coach);
        return Result.success(coach);
    }

    public Coach getCoachById(String id) {
        return DataStore.coaches.get(id);
    }

    public Result<String> coachLeave(String coachId, LocalDateTime leaveDate) {
        Coach coach = DataStore.coaches.get(coachId);
        if (coach == null) {
            return Result.error("教练不存在");
        }

        coach.getLeaveDates().add(leaveDate.toString());

        Optional<Course> affectedCourse = DataStore.courses.values().stream()
                .filter(c -> c.getCoachId().equals(coachId) && c.getStartTime().toLocalDate().equals(leaveDate.toLocalDate()))
                .findFirst();

        if (affectedCourse.isPresent()) {
            Course course = affectedCourse.get();
            Optional<Coach> replacement = findReplacementCoach(course.getVenue(), course.getStartTime(), course.getEndTime());
            if (replacement.isPresent()) {
                course.setCoachId(replacement.get().getId());
                course.setCoachName(replacement.get().getName());
                return Result.success("请假成功，已匹配替代教练：" + replacement.get().getName());
            }
            course.setStatus("CANCELLED");
            return Result.success("请假成功，暂无替代教练，课程已取消");
        }

        return Result.success("请假成功");
    }

    private Optional<Coach> findReplacementCoach(String venue, LocalDateTime startTime, LocalDateTime endTime) {
        return DataStore.coaches.values().stream()
                .filter(c -> c.getIsAvailable())
                .filter(c -> {
                    String slotKey = venue + "_" + startTime.toString();
                    return !DataStore.venueTimeSlots.containsKey(slotKey);
                })
                .findFirst();
    }

    public Result<String> rateCoach(String coachId, Double rating) {
        Coach coach = DataStore.coaches.get(coachId);
        if (coach == null) {
            return Result.error("教练不存在");
        }
        double totalScore = coach.getRating() * coach.getTotalRatings() + rating;
        int newTotal = coach.getTotalRatings() + 1;
        coach.setRating(totalScore / newTotal);
        coach.setTotalRatings(newTotal);
        return Result.success("评分成功");
    }
}
