package com.example.live.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 每日统计模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyStat {
    private String date;
    private Integer votes;
    private Integer users;
    private Integer views;
}