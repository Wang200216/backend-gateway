package com.example.live.service;

import com.example.live.model.LiveSchedule;
import com.example.live.model.LiveStatus;
import com.example.live.model.Stream;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 直播状态服务 - 支持多流独立控制
 */
@Service
public class LiveStatusService {

    private final StreamService streamService;
    private final LiveSchedule schedule;

    // 全局直播状态（用于兼容旧API）
    private boolean globalIsLive = false;
    private String globalStreamUrl = null;
    private String globalStreamId = null;
    private String globalLiveId = null;
    private String globalStartTime = null;
    private boolean globalIsScheduled = false;
    private String globalScheduledStartTime = null;
    private String globalScheduledEndTime = null;

    // 新增：每个流的独立状态
    private Map<String, StreamLiveStatus> streamStatusMap = new HashMap<>();

    public LiveStatusService(StreamService streamService, LiveSchedule schedule) {
        this.streamService = streamService;
        this.schedule = schedule;
        // 初始化所有流的状态为未直播
        initializeStreamStatus();
    }

    private void initializeStreamStatus() {
        for (Stream stream : streamService.getAllStreams()) {
            streamStatusMap.put(stream.getId(), new StreamLiveStatus());
        }
    }

    /**
     * 获取指定流的直播状态
     */
    public LiveStatus getLiveStatus(String streamId) {
        Stream activeStream = streamService.getActiveStream();
        
        // 如果指定了streamId，返回该流的状态
        if (streamId != null && !streamId.isEmpty()) {
            Stream stream = streamService.getStreamById(streamId);
            if (stream == null) {
                return createDefaultStatus(null);
            }
            
            StreamLiveStatus status = streamStatusMap.get(streamId);
            if (status == null) {
                status = new StreamLiveStatus();
                streamStatusMap.put(streamId, status);
            }
            
            return LiveStatus.builder()
                    .isLive(status.isLive)
                    .streamUrl(status.isLive ? stream.getUrl() : null)
                    .scheduledStartTime(status.scheduledStartTime)
                    .scheduledEndTime(status.scheduledEndTime)
                    .streamId(streamId)
                    .isScheduled(status.isScheduled)
                    .liveId(status.liveId)
                    .startTime(status.startTime)
                    .schedule(schedule)
                    .activeStreamUrl(stream.getUrl())
                    .activeStreamId(stream.getId())
                    .activeStreamName(stream.getName())
                    .build();
        }
        
        // 返回全局状态（兼容旧API）
        return createDefaultStatus(activeStream);
    }

    /**
     * 获取全局直播状态
     */
    public LiveStatus getLiveStatus() {
        Stream activeStream = streamService.getActiveStream();
        return createDefaultStatus(activeStream);
    }

    private LiveStatus createDefaultStatus(Stream activeStream) {
        // 更新schedule状态
        schedule.setScheduledStartTime(globalScheduledStartTime);
        schedule.setScheduledEndTime(globalScheduledEndTime);
        schedule.setStreamId(globalStreamId);
        schedule.setIsScheduled(globalIsScheduled);

        return LiveStatus.builder()
                .isLive(globalIsLive)
                .streamUrl(globalStreamUrl)
                .scheduledStartTime(globalScheduledStartTime)
                .scheduledEndTime(globalScheduledEndTime)
                .streamId(globalStreamId)
                .isScheduled(globalIsScheduled)
                .liveId(globalLiveId)
                .startTime(globalStartTime)
                .schedule(schedule)
                .activeStreamUrl(activeStream != null ? activeStream.getUrl() : null)
                .activeStreamId(activeStream != null ? activeStream.getId() : null)
                .activeStreamName(activeStream != null ? activeStream.getName() : null)
                .build();
    }

    /**
     * 启动指定流的直播
     */
    public LiveStatus startLive(String streamIdParam) {
        Stream selectedStream = null;

        if (streamIdParam != null && !streamIdParam.isEmpty()) {
            selectedStream = streamService.getStreamById(streamIdParam);
            if (selectedStream == null) {
                throw new IllegalArgumentException("指定的直播流不存在");
            }
            if (!selectedStream.getEnabled()) {
                throw new IllegalArgumentException("指定的直播流未启用");
            }
        } else {
            selectedStream = streamService.getActiveStream();
            if (selectedStream == null) {
                throw new IllegalArgumentException("没有可用的直播流");
            }
        }

        String streamId = selectedStream.getId();

        // 更新全局状态
        this.globalIsLive = true;
        this.globalStreamUrl = selectedStream.getUrl();
        this.globalStreamId = streamId;
        this.globalLiveId = UUID.randomUUID().toString();
        this.globalStartTime = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        this.globalIsScheduled = false;
        this.globalScheduledStartTime = null;
        this.globalScheduledEndTime = null;

        // 更新该流的独立状态
        StreamLiveStatus status = streamStatusMap.computeIfAbsent(streamId, k -> new StreamLiveStatus());
        status.isLive = true;
        status.streamUrl = selectedStream.getUrl();
        status.liveId = this.globalLiveId;
        status.startTime = this.globalStartTime;
        status.isScheduled = false;
        status.scheduledStartTime = null;
        status.scheduledEndTime = null;

        schedule.setIsScheduled(false);
        schedule.setScheduledStartTime(null);
        schedule.setScheduledEndTime(null);

        return getLiveStatus(streamId);
    }

    /**
     * 停止指定流的直播
     */
    public LiveStatus stopLive(String streamId) {
        if (streamId != null && !streamId.isEmpty()) {
            // 停止指定流的直播
            StreamLiveStatus status = streamStatusMap.get(streamId);
            if (status != null) {
                status.isLive = false;
                status.streamUrl = null;
                status.liveId = null;
                status.startTime = null;
                status.isScheduled = false;
                status.scheduledStartTime = null;
                status.scheduledEndTime = null;
            }
            
            // 检查是否还有其他流在直播
            boolean anyLive = streamStatusMap.values().stream().anyMatch(s -> s.isLive);
            
            // 如果没有任何流在直播，更新全局状态
            if (!anyLive) {
                this.globalIsLive = false;
                this.globalStreamUrl = null;
                this.globalStreamId = null;
                this.globalLiveId = null;
                this.globalStartTime = null;
                this.globalIsScheduled = false;
                this.globalScheduledStartTime = null;
                this.globalScheduledEndTime = null;

                schedule.setIsScheduled(false);
                schedule.setScheduledStartTime(null);
                schedule.setScheduledEndTime(null);
            }
            
            return getLiveStatus(streamId);
        }
        
        // 停止所有直播（旧行为）
        this.globalIsLive = false;
        this.globalStreamUrl = null;
        this.globalStreamId = null;
        this.globalLiveId = null;
        this.globalStartTime = null;
        this.globalIsScheduled = false;
        this.globalScheduledStartTime = null;
        this.globalScheduledEndTime = null;

        // 重置所有流的状态
        streamStatusMap.values().forEach(status -> {
            status.isLive = false;
            status.streamUrl = null;
            status.liveId = null;
            status.startTime = null;
            status.isScheduled = false;
            status.scheduledStartTime = null;
            status.scheduledEndTime = null;
        });

        schedule.setIsScheduled(false);
        schedule.setScheduledStartTime(null);
        schedule.setScheduledEndTime(null);

        return getLiveStatus();
    }

    /**
     * 停止所有直播（兼容旧API）
     */
    public LiveStatus stopLive() {
        return stopLive(null);
    }

    public LiveSchedule setSchedule(String scheduledStartTime, String scheduledEndTime, String streamIdParam) {
        if (scheduledStartTime == null || scheduledStartTime.isEmpty()) {
            throw new IllegalArgumentException("请设置直播开始时间");
        }

        long startTime = parseDateTime(scheduledStartTime);
        long now = System.currentTimeMillis();

        if (startTime <= now) {
            throw new IllegalArgumentException("开始时间必须晚于当前时间");
        }

        if (streamIdParam != null && !streamIdParam.isEmpty()) {
            Stream stream = streamService.getStreamById(streamIdParam);
            if (stream == null) {
                throw new IllegalArgumentException("指定的直播流不存在");
            }
            if (!stream.getEnabled()) {
                throw new IllegalArgumentException("指定的直播流未启用");
            }
        } else {
            Stream activeStream = streamService.getActiveStream();
            if (activeStream == null) {
                throw new IllegalArgumentException("没有可用的直播流");
            }
        }

        schedule.setScheduledStartTime(scheduledStartTime);
        schedule.setScheduledEndTime(scheduledEndTime);
        schedule.setStreamId(streamIdParam);
        schedule.setIsScheduled(true);

        this.globalScheduledStartTime = scheduledStartTime;
        this.globalScheduledEndTime = scheduledEndTime;
        this.globalStreamId = streamIdParam;
        this.globalIsScheduled = true;

        // 更新指定流的计划状态
        if (streamIdParam != null && !streamIdParam.isEmpty()) {
            StreamLiveStatus status = streamStatusMap.computeIfAbsent(streamIdParam, k -> new StreamLiveStatus());
            status.isScheduled = true;
            status.scheduledStartTime = scheduledStartTime;
            status.scheduledEndTime = scheduledEndTime;
        }

        return schedule;
    }

    public LiveSchedule getSchedule() {
        return schedule;
    }

    public LiveSchedule cancelSchedule() {
        schedule.setIsScheduled(false);
        schedule.setScheduledStartTime(null);
        schedule.setScheduledEndTime(null);
        schedule.setStreamId(null);

        this.globalIsScheduled = false;
        this.globalScheduledStartTime = null;
        this.globalScheduledEndTime = null;
        this.globalStreamId = null;

        // 重置所有流的计划状态
        streamStatusMap.values().forEach(status -> {
            status.isScheduled = false;
            status.scheduledStartTime = null;
            status.scheduledEndTime = null;
        });

        return schedule;
    }

    private long parseDateTime(String dateTimeStr) {
        try {
            return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    .atZone(java.time.ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();
        } catch (Exception e) {
            throw new IllegalArgumentException("无效的日期时间格式");
        }
    }

    /**
     * 内部类：存储单个流的直播状态
     */
    private static class StreamLiveStatus {
        boolean isLive = false;
        String streamUrl = null;
        String liveId = null;
        String startTime = null;
        boolean isScheduled = false;
        String scheduledStartTime = null;
        String scheduledEndTime = null;
    }
}
