package com.example.live.controller;

import com.example.live.model.DailyStat;
import com.example.live.model.response.ApiResponse;
import com.example.live.service.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 统计控制器
 */
@RestController
@RequestMapping("/api/admin/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/summary")
    public ApiResponse<Object> getSummary() {
        return ApiResponse.success(statisticsService.getSummary());
    }

    @GetMapping("/daily")
    public ApiResponse<List<DailyStat>> getDailyStats() {
        return ApiResponse.success(statisticsService.getDailyStats());
    }
}