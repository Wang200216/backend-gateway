package com.example.live.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 统计模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Statistics {
    private Integer totalVotes;
    private Integer totalUsers;
    private Integer views;
    private Integer likes;
    private Integer comments;
    private List<DailyStat> dailyStats;
}