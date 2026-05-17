package com.gym.controller;

import com.gym.model.Coach;
import com.gym.model.Result;
import com.gym.service.CoachService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/coaches")
@CrossOrigin
public class CoachController {

    @Autowired
    private CoachService coachService;

    @GetMapping
    public Result<List<Coach>> getAllCoaches() {
        return Result.success(coachService.getAllCoaches());
    }

    @PostMapping
    public Result<Coach> createCoach(@RequestBody Coach coach) {
        return coachService.createCoach(coach);
    }

    @GetMapping("/{id}")
    public Result<Coach> getCoachById(@PathVariable String id) {
        return Result.success(coachService.getCoachById(id));
    }

    @PostMapping("/{id}/leave")
    public Result<String> coachLeave(@PathVariable String id, @RequestBody Map<String, String> request) {
        LocalDateTime leaveDate = LocalDateTime.parse(request.get("leaveDate"));
        return coachService.coachLeave(id, leaveDate);
    }

    @PostMapping("/{id}/rate")
    public Result<String> rateCoach(@PathVariable String id, @RequestBody Map<String, Double> request) {
        return coachService.rateCoach(id, request.get("rating"));
    }
}
