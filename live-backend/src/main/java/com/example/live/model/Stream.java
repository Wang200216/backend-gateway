package com.example.live.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 直播流模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Stream {
    private String id;
    private String name;
    private String url;
    private String type;
    private Boolean enabled;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}