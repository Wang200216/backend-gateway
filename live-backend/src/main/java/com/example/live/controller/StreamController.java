package com.example.live.controller;

import com.example.live.model.Stream;
import com.example.live.model.response.ApiResponse;
import com.example.live.service.StreamService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 直播流管理控制器
 */
@RestController
@RequestMapping("/api/admin/streams")
public class StreamController {

    private final StreamService streamService;

    public StreamController(StreamService streamService) {
        this.streamService = streamService;
    }

    @GetMapping
    public ApiResponse<List<Stream>> getAllStreams() {
        return ApiResponse.success(streamService.getAllStreams());
    }

    @GetMapping("/{id}")
    public ApiResponse<Stream> getStreamById(@PathVariable String id) {
        Stream stream = streamService.getStreamById(id);
        if (stream == null) {
            return ApiResponse.error("直播流不存在");
        }
        return ApiResponse.success(stream);
    }

    @GetMapping("/active")
    public ApiResponse<Stream> getActiveStream() {
        Stream stream = streamService.getActiveStream();
        if (stream == null) {
            return ApiResponse.error("没有可用的直播流");
        }
        return ApiResponse.success(stream);
    }

    @PostMapping
    public ApiResponse<Stream> createStream(@RequestBody Stream stream) {
        Stream newStream = streamService.createStream(stream);
        return ApiResponse.success("直播流创建成功", newStream);
    }

    @PutMapping("/{id}")
    public ApiResponse<Stream> updateStream(@PathVariable String id, @RequestBody Stream stream) {
        Stream updated = streamService.updateStream(id, stream);
        if (updated == null) {
            return ApiResponse.error("直播流不存在");
        }
        return ApiResponse.success("直播流更新成功", updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteStream(@PathVariable String id) {
        boolean deleted = streamService.deleteStream(id);
        if (!deleted) {
            return ApiResponse.error("直播流不存在");
        }
        return ApiResponse.success("直播流删除成功", null);
    }
}