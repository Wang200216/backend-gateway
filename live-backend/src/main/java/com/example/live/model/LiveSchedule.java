package com.example.live.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 直播计划模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiveSchedule {
    private String scheduledStartTime;
    private String scheduledEndTime;
    private String streamId;
    private String debateId;
    private Boolean isScheduled;
}