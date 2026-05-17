package com.gym.controller;

import com.gym.model.CheckInRecord;
import com.gym.model.Result;
import com.gym.model.Statistics;
import com.gym.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping
    public Result<Statistics> getStatistics() {
        return Result.success(statisticsService.getStatistics());
    }

    @GetMapping("/checkins")
    public Result<List<CheckInRecord>> getAllCheckInRecords() {
        return Result.success(statisticsService.getAllCheckInRecords());
    }
}
