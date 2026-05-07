package com.example.live.controller;

import com.example.live.model.AIContent;
import com.example.live.model.Comment;
import com.example.live.model.response.ApiResponse;
import com.example.live.service.AIContentService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI内容管理控制器
 */
@RestController
@RequestMapping("/api")
public class AIContentController {

    private final AIContentService aiContentService;

    public AIContentController(AIContentService aiContentService) {
        this.aiContentService = aiContentService;
    }

    @GetMapping("/admin/ai-content")
    public ApiResponse<List<AIContent>> getAllContents() {
        return ApiResponse.success(aiContentService.getAllContents());
    }

    @GetMapping("/admin/ai-content/list")
    public ApiResponse<Map<String, Object>> getContentsByPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) String stream_id) {

        if (pageSize > 100) {
            return ApiResponse.error("pageSize最大值为100");
        }

        List<AIContent> filtered = aiContentService.filterContents(startTime, endTime, stream_id);
        int total = filtered.size();
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, total);

        List<AIContent> items = start >= total ? List.of() : filtered.subList(start, end);

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("items", items);
        result.put("timestamp", System.currentTimeMillis());

        return ApiResponse.success(result);
    }

    @GetMapping("/v1/admin/ai-content/list")
    public ApiResponse<Map<String, Object>> getContentsV1(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) String stream_id) {

        if (pageSize > 100) {
            return ApiResponse.error("pageSize最大值为100");
        }

        List<AIContent> filtered = aiContentService.filterContents(startTime, endTime, stream_id);
        int total = filtered.size();
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, total);

        List<AIContent> paginated = start >= total ? List.of() : filtered.subList(start, end);

        List<Map<String, Object>> items = paginated.stream().map(content -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", content.getId());
            item.put("content", content.getContent() != null ? content.getContent() : content.getText());
            item.put("type", "summary");
            item.put("timestamp", java.time.LocalDateTime.ofInstant(
                    java.time.Instant.ofEpochMilli(content.getTimestamp()),
                    java.time.ZoneId.systemDefault()).toString());
            item.put("position", content.getSide() != null ? content.getSide() : "left");
            item.put("confidence", content.getConfidence() != null ? content.getConfidence() : 0.95);

            Map<String, Object> stats = new HashMap<>();
            if (content.getStatistics() != null) {
                stats.put("views", content.getStatistics().getViews());
                stats.put("likes", content.getStatistics().getLikes());
            } else {
                stats.put("views", content.getViews() != null ? content.getViews() : 0);
                stats.put("likes", content.getLikes() != null ? content.getLikes() : 0);
            }
            stats.put("comments", content.getComments() != null ? content.getComments().size() : 0);
            item.put("statistics", stats);

            return item;
        }).toList();

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("page", page);
        result.put("items", items);

        return ApiResponse.success(result);
    }

    @GetMapping("/admin/ai-content/{id}")
    public ApiResponse<AIContent> getContentById(@PathVariable String id) {
        AIContent content = aiContentService.getContentById(id);
        if (content == null) {
            return ApiResponse.error("内容不存在");
        }
        return ApiResponse.success(content);
    }

    @PostMapping("/admin/ai-content")
    public ApiResponse<AIContent> createContent(@RequestBody Map<String, String> body) {
        String text = body.get("text");
        String side = body.get("side");
        String debate_id = body.get("debate_id");

        try {
            AIContent content = aiContentService.createContent(text, side, debate_id);
            return ApiResponse.success("内容创建成功", content);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/admin/ai-content/{id}")
    public ApiResponse<AIContent> updateContent(@PathVariable String id, @RequestBody Map<String, String> body) {
        String text = body.get("text");
        String side = body.get("side");
        String debate_id = body.get("debate_id");

        try {
            AIContent content = aiContentService.updateContent(id, text, side, debate_id);
            if (content == null) {
                return ApiResponse.error("内容不存在");
            }
            return ApiResponse.success("内容更新成功", content);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/admin/ai-content/{id}")
    public ApiResponse<Void> deleteContent(@PathVariable String id) {
        boolean deleted = aiContentService.deleteContent(id);
        if (!deleted) {
            return ApiResponse.error("内容不存在");
        }
        return ApiResponse.success("删除成功", null);
    }

    @GetMapping("/admin/ai-content/{id}/comments")
    public ApiResponse<Map<String, Object>> getComments(
            @PathVariable String id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {

        try {
            List<Comment> comments = aiContentService.getComments(id, page, pageSize);
            long total = aiContentService.getCommentCount(id);

            Map<String, Object> result = new HashMap<>();
            result.put("contentId", id);
            AIContent content = aiContentService.getContentById(id);
            result.put("contentText", content != null ? (content.getContent() != null ? content.getContent() : content.getText()) : "");
            result.put("total", total);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("comments", comments);
            result.put("timestamp", System.currentTimeMillis());

            return ApiResponse.success(result);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/v1/admin/ai-content/{id}/comments")
    public ApiResponse<Map<String, Object>> getCommentsV1(
            @PathVariable String id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {

        if (pageSize > 100) {
            return ApiResponse.error("pageSize最大值为100");
        }

        try {
            List<Comment> comments = aiContentService.getComments(id, page, pageSize);
            long total = aiContentService.getCommentCount(id);

            List<Map<String, Object>> formattedComments = comments.stream().map(comment -> {
                Map<String, Object> c = new HashMap<>();
                c.put("commentId", comment.getCommentId() != null ? comment.getCommentId() : comment.getId());
                String userId = comment.getUserId();
                if (userId == null) {
                    if ("匿名用户".equals(comment.getUser()) || comment.getUser() == null) {
                        userId = "anonymous";
                    }
                }
                c.put("userId", userId != null ? userId : "anonymous");
                c.put("nickname", comment.getNickname() != null ? comment.getNickname() : (comment.getUser() != null ? comment.getUser() : "匿名用户"));
                c.put("avatar", comment.getAvatar() != null ? comment.getAvatar() : "👤");
                c.put("content", comment.getContent() != null ? comment.getContent() : comment.getText());
                c.put("likes", comment.getLikes() != null ? comment.getLikes() : 0);
                c.put("timestamp", comment.getTimestamp());
                return c;
            }).toList();

            Map<String, Object> result = new HashMap<>();
            result.put("contentId", id);
            AIContent content = aiContentService.getContentById(id);
            result.put("contentText", content != null ? (content.getContent() != null ? content.getContent() : content.getText()) : "");
            result.put("total", total);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("comments", formattedComments);

            return ApiResponse.success(result);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/admin/ai-content/{id}/comments/{commentId}")
    public ApiResponse<Map<String, Object>> deleteComment(
            @PathVariable String id,
            @PathVariable String commentId,
            @RequestBody(required = false) Map<String, Object> body) {

        String reason = body != null ? (String) body.get("reason") : "";
        Boolean notifyUsers = body != null ? (Boolean) body.get("notifyUsers") : true;

        try {
            boolean deleted = aiContentService.deleteComment(id, commentId);
            if (!deleted) {
                return ApiResponse.error("评论不存在");
            }

            Map<String, Object> result = new HashMap<>();
            result.put("contentId", id);
            result.put("commentId", commentId);
            result.put("deleted", true);

            return ApiResponse.success("评论已删除", result);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/v1/admin/ai-content/{id}/comments/{commentId}")
    public ApiResponse<Map<String, Object>> deleteCommentV1(
            @PathVariable String id,
            @PathVariable String commentId,
            @RequestBody(required = false) Map<String, Object> body) {

        try {
            boolean deleted = aiContentService.deleteComment(id, commentId);
            if (!deleted) {
                return ApiResponse.error("评论ID " + commentId + " 不存在或不属于内容ID " + id);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("commentId", commentId);
            result.put("contentId", id);
            result.put("deleteTime", null);

            return ApiResponse.success("评论已删除", result);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}