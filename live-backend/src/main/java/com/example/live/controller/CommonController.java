package com.example.live.controller;

import com.example.live.model.AIContent;
import com.example.live.model.Comment;
import com.example.live.model.response.ApiResponse;
import com.example.live.service.AIContentService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通用API控制器 - 处理评论、点赞等通用接口
 */
@RestController
@RequestMapping("/api")
public class CommonController {

    private final AIContentService aiContentService;

    public CommonController(AIContentService aiContentService) {
        this.aiContentService = aiContentService;
    }

    // ==================== Comment API ====================

    @PostMapping("/comment")
    public ApiResponse<Comment> addComment(@RequestBody Map<String, Object> body) {
        String contentId = (String) body.get("contentId");
        String userId = (String) body.get("userId");
        String commentContent = (String) body.get("content");
        String userName = (String) body.get("userName");
        String avatar = (String) body.get("avatar");

        // 查找对应的AI内容
        AIContent aiContent = aiContentService.getContentById(contentId);
        if (aiContent == null) {
            return ApiResponse.error("内容不存在");
        }

        // 创建新评论 - 使用正确的字段名 nickname 和 text
        Comment newComment = Comment.builder()
                .id("comment-" + System.currentTimeMillis())
                .userId(userId)
                .nickname(userName != null ? userName : "匿名用户")
                .user(userName != null ? userName : "匿名用户")
                .avatar(avatar != null ? avatar : "")
                .content(commentContent)
                .text(commentContent)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .likes(0)
                .build();

        // 添加评论到内容的评论列表中
        if (aiContent.getComments() == null) {
            aiContent.setComments(new java.util.ArrayList<>());
        }
        aiContent.getComments().add(newComment);

        return ApiResponse.success("评论成功", newComment);
    }

    @GetMapping("/comment")
    public ApiResponse<List<Comment>> getComments(@RequestParam String contentId,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "20") int pageSize) {
        List<Comment> comments = aiContentService.getComments(contentId, page, pageSize);
        return ApiResponse.success(comments);
    }

    @DeleteMapping("/comment")
    public ApiResponse<String> deleteComment(@RequestParam String contentId, @RequestParam String commentId) {
        boolean deleted = aiContentService.deleteComment(contentId, commentId);
        if (deleted) {
            return ApiResponse.success("删除成功");
        } else {
            return ApiResponse.error("删除失败，评论不存在");
        }
    }

    // ==================== Like API ====================

    @PostMapping("/like")
    public ApiResponse<Map<String, Object>> addLike(@RequestBody Map<String, Object> body) {
        String contentId = (String) body.get("contentId");
        String userId = (String) body.get("userId");
        String targetType = (String) body.get("type"); // "ai-content" or "comment"

        // 处理AI内容点赞
        if ("ai-content".equalsIgnoreCase(targetType) || contentId.startsWith("ai-content")) {
            AIContent content = aiContentService.getContentById(contentId);
            if (content == null) {
                return ApiResponse.error("内容不存在");
            }

            // 更新点赞数（模拟用户点赞）
            content.setLikes(content.getLikes() + 1);
            content = aiContentService.getContentById(contentId);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "点赞成功");
            result.put("contentId", contentId);
            result.put("likes", content.getLikes());
            result.put("type", "ai-content");

            return ApiResponse.success(result);
        }

        // 处理评论点赞（如果需要）
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "点赞成功");
        result.put("contentId", contentId);
        result.put("type", targetType);

        return ApiResponse.success(result);
    }

    @GetMapping("/like")
    public ApiResponse<Map<String, Object>> getLikes(@RequestParam String contentId) {
        AIContent content = aiContentService.getContentById(contentId);
        if (content == null) {
            return ApiResponse.error("内容不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("contentId", contentId);
        result.put("likes", content.getLikes());
        result.put("liked", false); // 默认未点赞

        return ApiResponse.success(result);
    }
}