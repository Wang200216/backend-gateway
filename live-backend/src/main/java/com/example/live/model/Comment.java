package com.example.live.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 评论模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Comment {
    private String commentId;
    private String id;
    private String userId;
    private String nickname;
    private String user;
    private String avatar;
    private String content;
    private String text;
    private Integer likes;
    private String timestamp;
    private String time;
}