package com.example.live.service;

import com.example.live.model.AIContent;
import com.example.live.model.Comment;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * AI内容服务
 */
@Service
public class AIContentService {

    private final List<AIContent> aiContents;

    public AIContentService(List<AIContent> aiContents) {
        this.aiContents = aiContents;
    }

    public List<AIContent> getAllContents() {
        return aiContents;
    }

    public List<AIContent> getContentsByPage(int page, int pageSize) {
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, aiContents.size());

        if (start >= aiContents.size()) {
            return new ArrayList<>();
        }

        return aiContents.subList(start, end);
    }

    public long getTotalCount() {
        return aiContents.size();
    }

    public AIContent getContentById(String id) {
        return aiContents.stream()
                .filter(content -> content.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public AIContent createContent(String content, String side, String debateId) {
        if (content == null || content.isEmpty()) {
            throw new IllegalArgumentException("内容不能为空");
        }
        if (side == null || (!"left".equalsIgnoreCase(side) && !"right".equalsIgnoreCase(side))) {
            throw new IllegalArgumentException("side 必须是 'left' 或 'right'");
        }

        AIContent newContent = AIContent.builder()
                .id(UUID.randomUUID().toString())
                .debateId(debateId != null ? debateId : "debate-default-001")
                .content(content.trim())
                .side(side.toLowerCase())
                .timestamp(System.currentTimeMillis())
                .comments(new ArrayList<>())
                .likes(0)
                .confidence(0.95)
                .build();

        aiContents.add(newContent);
        return newContent;
    }

    public AIContent updateContent(String id, String content, String side, String debateId) {
        int index = -1;
        for (int i = 0; i < aiContents.size(); i++) {
            if (aiContents.get(i).getId().equals(id)) {
                index = i;
                break;
            }
        }

        if (index == -1) {
            return null;
        }

        AIContent existing = aiContents.get(index);

        if (side != null && !"left".equalsIgnoreCase(side) && !"right".equalsIgnoreCase(side)) {
            throw new IllegalArgumentException("side 必须是 'left' 或 'right'");
        }

        AIContent updated = AIContent.builder()
                .id(existing.getId())
                .debateId(debateId != null ? debateId : existing.getDebateId())
                .content(content != null ? content.trim() : existing.getContent())
                .side(side != null ? side.toLowerCase() : existing.getSide())
                .timestamp(existing.getTimestamp())
                .comments(existing.getComments())
                .likes(existing.getLikes())
                .confidence(existing.getConfidence())
                .statistics(existing.getStatistics())
                .build();

        aiContents.set(index, updated);
        return updated;
    }

    public boolean deleteContent(String id) {
        return aiContents.removeIf(content -> content.getId().equals(id));
    }

    public List<Comment> getComments(String contentId, int page, int pageSize) {
        AIContent content = getContentById(contentId);
        if (content == null) {
            throw new IllegalArgumentException("AI内容不存在");
        }

        List<Comment> comments = content.getComments() != null ? content.getComments() : new ArrayList<>();

        // 按时间倒序排序
        comments.sort((a, b) -> {
            try {
                LocalDateTime timeA = LocalDateTime.parse(a.getTimestamp(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                LocalDateTime timeB = LocalDateTime.parse(b.getTimestamp(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                return timeB.compareTo(timeA);
            } catch (Exception e) {
                return 0;
            }
        });

        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, comments.size());

        if (start >= comments.size()) {
            return new ArrayList<>();
        }

        return comments.subList(start, end);
    }

    public long getCommentCount(String contentId) {
        AIContent content = getContentById(contentId);
        if (content == null) {
            throw new IllegalArgumentException("AI内容不存在");
        }
        return content.getComments() != null ? content.getComments().size() : 0;
    }

    public boolean deleteComment(String contentId, String commentId) {
        AIContent content = getContentById(contentId);
        if (content == null) {
            throw new IllegalArgumentException("AI内容不存在");
        }

        List<Comment> comments = content.getComments();
        if (comments == null || comments.isEmpty()) {
            return false;
        }

        boolean removed = comments.removeIf(comment -> {
            String cId = comment.getCommentId() != null ? comment.getCommentId() : comment.getId();
            return cId != null && cId.equals(commentId);
        });

        if (removed && content.getStatistics() != null) {
            content.getStatistics().setComments(comments.size());
        }

        return removed;
    }

    public List<AIContent> filterContents(String startTime, String endTime, String streamId) {
        return aiContents.stream()
                .filter(content -> {
                    if (startTime != null && !startTime.isEmpty()) {
                        try {
                            LocalDateTime start = LocalDateTime.parse(startTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                            LocalDateTime contentTime = LocalDateTime.ofInstant(
                                    java.time.Instant.ofEpochMilli(content.getTimestamp()),
                                    java.time.ZoneId.systemDefault());
                            if (contentTime.isBefore(start)) {
                                return false;
                            }
                        } catch (Exception e) {
                            // ignore
                        }
                    }
                    if (endTime != null && !endTime.isEmpty()) {
                        try {
                            LocalDateTime end = LocalDateTime.parse(endTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                            LocalDateTime contentTime = LocalDateTime.ofInstant(
                                    java.time.Instant.ofEpochMilli(content.getTimestamp()),
                                    java.time.ZoneId.systemDefault());
                            if (contentTime.isAfter(end)) {
                                return false;
                            }
                        } catch (Exception e) {
                            // ignore
                        }
                    }
                    if (streamId != null && !streamId.isEmpty()) {
                        String contentStreamId = content.getStreamId();
                        if (contentStreamId == null || !contentStreamId.equals(streamId)) {
                            return false;
                        }
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }
}