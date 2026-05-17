package com.gym.controller;

import com.gym.model.Course;
import com.gym.model.Result;
import com.gym.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@CrossOrigin
public class CourseController {

    @Autowired
    private CourseService courseService;

    @PostMapping
    public Result<Course> createCourse(@RequestBody Course course) {
        return courseService.createCourse(course);
    }

    @GetMapping
    public Result<List<Course>> getAllCourses() {
        return Result.success(courseService.getAllCourses());
    }

    @GetMapping("/{id}")
    public Result<Course> getCourseById(@PathVariable String id) {
        return Result.success(courseService.getCourseById(id));
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteCourse(@PathVariable String id) {
        return courseService.deleteCourse(id);
    }
}
