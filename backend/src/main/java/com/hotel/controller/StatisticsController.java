package com.hotel.controller;

import com.hotel.common.Result;
import com.hotel.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.success(statisticsService.getDashboard());
    }

    @GetMapping("/query")
    public Result<Map<String, Object>> query(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Long roomTypeId,
            @RequestParam(required = false) String roomNumber) {
        return Result.success(statisticsService.query(startDate, endDate, roomTypeId, roomNumber));
    }
}
