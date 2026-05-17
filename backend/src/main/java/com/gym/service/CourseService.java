package com.gym.service;

import com.gym.model.*;
import com.gym.store.DataStore;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CourseService {

    public Result<Course> createCourse(Course course) {
        String slotKey = course.getVenue() + "_" + course.getStartTime().toString();

        if (DataStore.venueTimeSlots.containsKey(slotKey)) {
            return Result.error("该场地在该时间段已被占用");
        }

        course.setId(DataStore.generateId());
        Coach coach = DataStore.coaches.get(course.getCoachId());
        if (coach != null) {
            course.setCoachName(coach.getName());
        }

        DataStore.courses.put(course.getId(), course);
        DataStore.venueTimeSlots.put(slotKey, new ArrayList<>());

        return Result.success(course);
    }

    public List<Course> getAllCourses() {
        return new ArrayList<>(DataStore.courses.values());
    }

    public Course getCourseById(String id) {
        return DataStore.courses.get(id);
    }

    public Result<String> deleteCourse(String id) {
        Course course = DataStore.courses.remove(id);
        if (course != null) {
            String slotKey = course.getVenue() + "_" + course.getStartTime().toString();
            DataStore.venueTimeSlots.remove(slotKey);
            return Result.success("删除成功");
        }
        return Result.error("课程不存在");
    }
}
