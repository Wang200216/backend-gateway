package com.example.live.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 辩论模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Debate {
    private String id;
    private String title;
    private String description;
    private String leftTitle;
    private String rightTitle;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}