package com.example.live.controller;

import com.example.live.model.LiveSchedule;
import com.example.live.model.LiveStatus;
import com.example.live.model.response.ApiResponse;
import com.example.live.service.LiveStatusService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 直播管理控制器
 */
@RestController
@RequestMapping("/api")
public class LiveController {

    private final LiveStatusService liveStatusService;

    public LiveController(LiveStatusService liveStatusService) {
        this.liveStatusService = liveStatusService;
    }

    @GetMapping("/admin/live/status")
    public ApiResponse<LiveStatus> getLiveStatus(@RequestParam(required = false) String streamId) {
        return ApiResponse.success(liveStatusService.getLiveStatus(streamId));
    }

    @PostMapping("/admin/live/control")
    public ApiResponse<Map<String, Object>> controlLive(@RequestBody Map<String, String> body) {
        String action = body.get("action");
        String streamUrl = body.get("streamUrl");

        try {
            if ("start".equalsIgnoreCase(action)) {
                LiveStatus status = liveStatusService.startLive(null);
                return ApiResponse.success("直播已开始", Map.of(
                        "status", "started",
                        "streamUrl", status.getStreamUrl()
                ));
            } else if ("stop".equalsIgnoreCase(action)) {
                liveStatusService.stopLive();
                return ApiResponse.success("直播已停止", Map.of(
                        "status", "stopped"
                ));
            } else {
                return ApiResponse.error("无效的操作");
            }
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/live/control")
    public ApiResponse<Map<String, Object>> userControlLive(@RequestBody Map<String, String> body) {
        String action = body.get("action");
        String streamId = body.get("streamId");

        try {
            if ("start".equalsIgnoreCase(action)) {
                LiveStatus status = liveStatusService.startLive(streamId);
                return ApiResponse.success("直播已开始", Map.of(
                        "status", "started",
                        "streamUrl", status.getStreamUrl(),
                        "streamId", status.getStreamId()
                ));
            } else if ("stop".equalsIgnoreCase(action)) {
                liveStatusService.stopLive();
                return ApiResponse.success("直播已停止", Map.of(
                        "status", "stopped"
                ));
            } else {
                return ApiResponse.error("无效的操作，action 必须是 'start' 或 'stop'");
            }
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/admin/live/schedule")
    public ApiResponse<LiveSchedule> setSchedule(@RequestBody Map<String, String> body) {
        String scheduledStartTime = body.get("scheduledStartTime");
        String scheduledEndTime = body.get("scheduledEndTime");
        String streamId = body.get("streamId");

        try {
            LiveSchedule schedule = liveStatusService.setSchedule(scheduledStartTime, scheduledEndTime, streamId);
            return ApiResponse.success("直播计划已设置", schedule);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/admin/live/schedule")
    public ApiResponse<LiveSchedule> getSchedule() {
        return ApiResponse.success(liveStatusService.getSchedule());
    }

    @PostMapping("/admin/live/schedule/cancel")
    public ApiResponse<Void> cancelSchedule() {
        liveStatusService.cancelSchedule();
        return ApiResponse.success("直播计划已取消", null);
    }

    @PostMapping("/admin/live/setup-and-start")
    public ApiResponse<Map<String, Object>> setupAndStart(@RequestBody Map<String, Object> body) {
        String streamId = (String) body.get("streamId");
        String scheduledStartTime = (String) body.get("scheduledStartTime");
        String scheduledEndTime = (String) body.get("scheduledEndTime");
        Boolean startNow = (Boolean) body.get("startNow");

        try {
            if (Boolean.TRUE.equals(startNow)) {
                LiveStatus status = liveStatusService.startLive(streamId);
                return ApiResponse.success("直播已开始", Map.of(
                        "isLive", true,
                        "streamUrl", status.getStreamUrl(),
                        "streamId", status.getStreamId()
                ));
            } else {
                LiveSchedule schedule = liveStatusService.setSchedule(scheduledStartTime, scheduledEndTime, streamId);
                return ApiResponse.success("直播计划已设置", Map.of(
                        "isLive", false,
                        "schedule", schedule
                ));
            }
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}