package com.example.live.controller;

import com.example.live.model.*;
import com.example.live.model.response.ApiResponse;
import com.example.live.service.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * v1版本API控制器 - 前端主要调用的接口
 */
@RestController
@RequestMapping("/api/v1")
public class V1Controller {

    private final LiveStatusService liveStatusService;
    private final VoteService voteService;
    private final AIContentService aiContentService;
    private final StreamService streamService;
    private final DebateService debateService;
    private final StatisticsService statisticsService;

    public V1Controller(LiveStatusService liveStatusService, VoteService voteService,
                        AIContentService aiContentService, StreamService streamService,
                        DebateService debateService, StatisticsService statisticsService) {
        this.liveStatusService = liveStatusService;
        this.voteService = voteService;
        this.aiContentService = aiContentService;
        this.streamService = streamService;
        this.debateService = debateService;
        this.statisticsService = statisticsService;
    }

    // ==================== Dashboard API ====================

    @GetMapping("/admin/dashboard")
    public ApiResponse<Map<String, Object>> getDashboard(@RequestParam(required = false) String stream_id) {
        String streamId = stream_id;
        
        // 如果没有提供streamId，获取第一个启用的流
        if (streamId == null || streamId.isEmpty()) {
            Stream activeStream = streamService.getActiveStream();
            streamId = activeStream != null ? activeStream.getId() : "stream-001";
        }

        // 获取指定流的直播状态
        LiveStatus liveStatus = liveStatusService.getLiveStatus(streamId);
        
        // 获取投票结果
        VoteResult voteResult = voteService.getVotes();
        
        // 获取AI内容
        List<AIContent> aiContents = aiContentService.getAllContents();
        
        // 获取辩题
        Debate debate = debateService.getDebate();

        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("streamId", streamId);
        dashboard.put("isLive", liveStatus.getIsLive());
        dashboard.put("streamUrl", liveStatus.getStreamUrl());
        dashboard.put("aiStatus", liveStatus.getIsLive() ? "running" : "idle");
        dashboard.put("voteResult", voteResult);
        dashboard.put("debate", debate);
        dashboard.put("aiContents", aiContents);
        dashboard.put("timestamp", System.currentTimeMillis());

        return ApiResponse.success(dashboard);
    }

    // ==================== Live API ====================

    @PostMapping("/admin/live/start")
    public ApiResponse<Map<String, Object>> startLive(@RequestBody Map<String, Object> body) {
        String streamId = (String) body.get("streamId");
        Boolean autoStartAI = (Boolean) body.get("autoStartAI");
        Boolean notifyUsers = body.get("notifyUsers") != null ? (Boolean) body.get("notifyUsers") : true;

        try {
            LiveStatus status = liveStatusService.startLive(streamId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "直播已开始");
            result.put("streamId", status.getStreamId());
            result.put("streamUrl", status.getStreamUrl());
            result.put("liveId", status.getLiveId());
            result.put("isLive", true);
            result.put("autoStartAI", autoStartAI != null ? autoStartAI : false);
            result.put("notifyUsers", notifyUsers);

            return ApiResponse.success(result);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/admin/live/stop")
    public ApiResponse<Map<String, Object>> stopLive(@RequestBody Map<String, Object> body) {
        String streamId = (String) body.get("streamId");
        Boolean saveStatistics = body.get("saveStatistics") != null ? (Boolean) body.get("saveStatistics") : true;
        Boolean notifyUsers = body.get("notifyUsers") != null ? (Boolean) body.get("notifyUsers") : true;

        try {
            LiveStatus status = liveStatusService.stopLive(streamId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "直播已停止");
            result.put("streamId", streamId);
            result.put("isLive", false);
            result.put("saveStatistics", saveStatistics);
            result.put("notifyUsers", notifyUsers);

            return ApiResponse.success(result);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/admin/live/update-votes")
    public ApiResponse<Map<String, Object>> updateVotes(@RequestBody Map<String, Object> body) {
        String action = (String) body.get("action");
        Integer leftVotes = (Integer) body.get("leftVotes");
        Integer rightVotes = (Integer) body.get("rightVotes");
        String reason = (String) body.get("reason");
        Boolean notifyUsers = body.get("notifyUsers") != null ? (Boolean) body.get("notifyUsers") : true;

        VoteResult result;
        if ("reset".equalsIgnoreCase(action)) {
            result = voteService.resetVotes();
        } else if ("add".equalsIgnoreCase(action)) {
            // 增加票数
            VoteResult current = voteService.getVotes();
            if (leftVotes != null && leftVotes > 0) {
                result = voteService.updateVotes(current.getLeftVotes() + leftVotes, null);
            } else if (rightVotes != null && rightVotes > 0) {
                result = voteService.updateVotes(null, current.getRightVotes() + rightVotes);
            } else {
                result = voteService.updateVotes(leftVotes, rightVotes);
            }
        } else {
            result = voteService.updateVotes(leftVotes, rightVotes);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "票数更新成功");
        response.put("voteResult", result);
        response.put("reason", reason);
        response.put("notifyUsers", notifyUsers);

        return ApiResponse.success(response);
    }

    @PostMapping("/admin/live/reset-votes")
    public ApiResponse<Map<String, Object>> resetVotes(@RequestBody Map<String, Object> body) {
        Map<String, Object> resetTo = (Map<String, Object>) body.get("resetTo");
        Integer leftVotes = resetTo != null ? (Integer) resetTo.get("leftVotes") : 0;
        Integer rightVotes = resetTo != null ? (Integer) resetTo.get("rightVotes") : 0;
        Boolean saveBackup = body.get("saveBackup") != null ? (Boolean) body.get("saveBackup") : true;
        Boolean notifyUsers = body.get("notifyUsers") != null ? (Boolean) body.get("notifyUsers") : true;

        // 设置票数
        voteService.updateVotes(leftVotes != null ? leftVotes : 0, rightVotes != null ? rightVotes : 0);
        VoteResult result = voteService.getVotes();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "票数已重置");
        response.put("voteResult", result);
        response.put("saveBackup", saveBackup);
        response.put("notifyUsers", notifyUsers);

        return ApiResponse.success(response);
    }

    @GetMapping("/admin/live/viewers")
    public ApiResponse<Map<String, Object>> getViewers(@RequestParam(required = false) String stream_id) {
        Map<String, Object> result = new HashMap<>();
        
        if (stream_id != null && !stream_id.isEmpty()) {
            // 返回指定流的观看人数
            Stream stream = streamService.getStreamById(stream_id);
            if (stream != null) {
                result.put("streamId", stream_id);
                result.put("viewers", (int) (Math.random() * 500) + 100);
                result.put("timestamp", System.currentTimeMillis());
            } else {
                return ApiResponse.error("直播流不存在");
            }
        } else {
            // 返回所有流的观看人数
            List<Stream> streams = streamService.getAllStreams();
            Map<String, Integer> streamViewers = new HashMap<>();
            int totalConnections = 0;
            
            for (Stream stream : streams) {
                int viewers = (int) (Math.random() * 300) + 50;
                streamViewers.put(stream.getId(), viewers);
                totalConnections += viewers;
            }
            
            result.put("streams", streamViewers);
            result.put("totalConnections", totalConnections);
            result.put("timestamp", System.currentTimeMillis());
        }

        return ApiResponse.success(result);
    }

    // ==================== AI API ====================

    @PostMapping("/admin/ai/start")
    public ApiResponse<Map<String, Object>> startAI(@RequestBody Map<String, Object> body) {
        Map<String, Object> settings = (Map<String, Object>) body.get("settings");
        String streamId = (String) body.get("streamId");
        Boolean notifyUsers = body.get("notifyUsers") != null ? (Boolean) body.get("notifyUsers") : true;

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "AI识别已启动");
        result.put("status", "running");
        result.put("settings", settings != null ? settings : Map.of(
                "mode", "realtime",
                "sensitivity", "high",
                "minConfidence", 0.7
        ));
        result.put("streamId", streamId);
        result.put("notifyUsers", notifyUsers);
        result.put("timestamp", System.currentTimeMillis());

        return ApiResponse.success(result);
    }

    @PostMapping("/admin/ai/stop")
    public ApiResponse<Map<String, Object>> stopAI(@RequestBody Map<String, Object> body) {
        String streamId = (String) body.get("streamId");
        Boolean saveHistory = body.get("saveHistory") != null ? (Boolean) body.get("saveHistory") : true;
        Boolean notifyUsers = body.get("notifyUsers") != null ? (Boolean) body.get("notifyUsers") : true;

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "AI识别已停止");
        result.put("status", "stopped");
        result.put("streamId", streamId);
        result.put("saveHistory", saveHistory);
        result.put("notifyUsers", notifyUsers);
        result.put("timestamp", System.currentTimeMillis());

        return ApiResponse.success(result);
    }

    @PostMapping("/admin/ai/toggle")
    public ApiResponse<Map<String, Object>> toggleAI(@RequestBody Map<String, Object> body) {
        String action = (String) body.get("action");
        Boolean notifyUsers = body.get("notifyUsers") != null ? (Boolean) body.get("notifyUsers") : true;

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "pause".equalsIgnoreCase(action) ? "AI识别已暂停" : "AI识别已恢复");
        result.put("status", "pause".equalsIgnoreCase(action) ? "paused" : "running");
        result.put("action", action);
        result.put("notifyUsers", notifyUsers);
        result.put("timestamp", System.currentTimeMillis());

        return ApiResponse.success(result);
    }

    // ==================== Votes API ====================

    @GetMapping("/votes")
    public ApiResponse<VoteResult> getVotes(@RequestParam(required = false) String stream_id) {
        VoteResult result = voteService.getVotes();
        return ApiResponse.success(result);
    }

    @PostMapping("/user-vote")
    public ApiResponse<VoteResult> userVote(@RequestBody Map<String, Object> body) {
        // 支持多种请求格式
        Integer leftVotes = null;
        Integer rightVotes = null;
        String side = null;
        String userId = null;

        // 处理包装格式 { request: {...} }
        if (body.containsKey("request")) {
            Map<String, Object> request = (Map<String, Object>) body.get("request");
            leftVotes = (Integer) request.get("leftVotes");
            rightVotes = (Integer) request.get("rightVotes");
            side = (String) request.get("side");
            userId = (String) request.get("userId");
        } else {
            leftVotes = (Integer) body.get("leftVotes");
            rightVotes = (Integer) body.get("rightVotes");
            side = (String) body.get("side");
            userId = (String) body.get("userId");
        }

        // 如果提供了side参数，根据side计算票数
        if (side != null && (leftVotes == null || rightVotes == null)) {
            int voteCount = leftVotes != null ? leftVotes : (rightVotes != null ? rightVotes : 50);
            if ("left".equalsIgnoreCase(side)) {
                leftVotes = voteCount;
                rightVotes = 100 - voteCount;
            } else {
                rightVotes = voteCount;
                leftVotes = 100 - voteCount;
            }
        }

        // 更新票数
        VoteResult result = voteService.updateVotes(leftVotes, rightVotes);
        return ApiResponse.success("投票成功", result);
    }

    // ==================== AI Content API ====================

    @GetMapping("/ai-content")
    public ApiResponse<List<AIContent>> getAiContent(@RequestParam(required = false) String stream_id) {
        List<AIContent> contents = aiContentService.getAllContents();
        return ApiResponse.success(contents);
    }

    // ==================== Debate Topic API ====================

    @GetMapping("/debate-topic")
    public ApiResponse<Debate> getDebateTopic(@RequestParam(required = false) String stream_id) {
        Debate debate = debateService.getDebate();
        return ApiResponse.success(debate);
    }

    // ==================== Streams API ====================

    @GetMapping("/admin/streams")
    public ApiResponse<Map<String, Object>> getStreamsV1() {
        List<Stream> streams = streamService.getAllStreams();
        
        // 为每个流添加直播状态
        List<Map<String, Object>> streamsWithStatus = streams.stream().map(stream -> {
            Map<String, Object> streamMap = new HashMap<>();
            streamMap.put("id", stream.getId());
            streamMap.put("name", stream.getName());
            streamMap.put("url", stream.getUrl());
            streamMap.put("type", stream.getType());
            streamMap.put("enabled", stream.getEnabled());
            streamMap.put("description", stream.getDescription());
            streamMap.put("createdAt", stream.getCreatedAt());
            streamMap.put("updatedAt", stream.getUpdatedAt());
            
            // 添加该流的直播状态
            LiveStatus liveStatus = liveStatusService.getLiveStatus(stream.getId());
            streamMap.put("liveStatus", liveStatus);
            
            return streamMap;
        }).collect(java.util.stream.Collectors.toList());
        
        Map<String, Object> result = new HashMap<>();
        result.put("streams", streamsWithStatus);
        result.put("total", streams.size());
        result.put("timestamp", System.currentTimeMillis());

        return ApiResponse.success(result);
    }

    @PostMapping("/admin/streams")
    public ApiResponse<Stream> createStreamV1(@RequestBody Stream stream) {
        Stream newStream = streamService.createStream(stream);
        return ApiResponse.success("直播流创建成功", newStream);
    }

    @PutMapping("/admin/streams/{id}")
    public ApiResponse<Stream> updateStreamV1(@PathVariable String id, @RequestBody Stream stream) {
        Stream updated = streamService.updateStream(id, stream);
        if (updated == null) {
            return ApiResponse.error("直播流不存在");
        }
        return ApiResponse.success("直播流更新成功", updated);
    }

    @DeleteMapping("/admin/streams/{id}")
    public ApiResponse<Void> deleteStreamV1(@PathVariable String id) {
        boolean deleted = streamService.deleteStream(id);
        if (!deleted) {
            return ApiResponse.error("直播流不存在");
        }
        return ApiResponse.success("直播流删除成功", null);
    }
}