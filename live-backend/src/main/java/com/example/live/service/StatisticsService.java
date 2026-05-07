package com.example.live.service;

import com.example.live.model.DailyStat;
import com.example.live.model.Statistics;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 统计服务
 */
@Service
public class StatisticsService {

    private final Statistics statistics;
    private final UserService userService;
    private final StreamService streamService;

    public StatisticsService(Statistics statistics, UserService userService, StreamService streamService) {
        this.statistics = statistics;
        this.userService = userService;
        this.streamService = streamService;
    }

    public Statistics getStatistics() {
        return statistics;
    }

    public List<DailyStat> getDailyStats() {
        return statistics.getDailyStats() != null ? statistics.getDailyStats() : List.of();
    }

    public Map<String, Object> getSummary() {
        int totalUsers = userService.getAllUsers().size();
        int totalStreams = streamService.getAllStreams().size();
        int totalLiveDays = statistics.getDailyStats() != null ? statistics.getDailyStats().size() : 0;

        // 用 Map 代替匿名内部类，彻底解决编译错误
        return Map.of(
                "totalVotes", statistics.getTotalVotes(),
                "totalUsers", totalUsers,
                "totalStreams", totalStreams,
                "totalLiveDays", totalLiveDays
        );
    }
}