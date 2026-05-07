package com.example.live.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * AI内容模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIContent {
    private String id;
    private String debateId;
    private String content;
    private String text;
    private String side;
    private Long timestamp;
    private List<Comment> comments;
    private Integer likes;
    private Integer views;
    private Double confidence;
    private Statistics statistics;
    private String streamId;
}