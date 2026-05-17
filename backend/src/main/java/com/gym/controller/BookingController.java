package com.gym.controller;

import com.gym.model.Booking;
import com.gym.model.Result;
import com.gym.model.WaitlistEntry;
import com.gym.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping
    public Result<Object> bookCourse(@RequestBody Map<String, String> request) {
        return bookingService.bookCourse(request.get("courseId"), request.get("memberId"));
    }

    @PostMapping("/{id}/cancel")
    public Result<String> cancelBooking(@PathVariable String id) {
        return bookingService.cancelBooking(id);
    }

    @PostMapping("/checkin")
    public Result<String> checkIn(@RequestBody Map<String, String> request) {
        return bookingService.checkIn(request.get("courseId"), request.get("memberId"));
    }

    @GetMapping
    public Result<List<Booking>> getAllBookings() {
        return Result.success(bookingService.getAllBookings());
    }

    @GetMapping("/waitlist/{courseId}")
    public Result<List<WaitlistEntry>> getWaitlistByCourseId(@PathVariable String courseId) {
        return Result.success(bookingService.getWaitlistByCourseId(courseId));
    }

    @GetMapping("/waitlist")
    public Result<List<WaitlistEntry>> getAllWaitlistEntries() {
        return Result.success(bookingService.getAllWaitlistEntries());
    }
}
