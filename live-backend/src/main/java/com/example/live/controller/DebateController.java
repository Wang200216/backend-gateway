package com.example.live.controller;

import com.example.live.model.Debate;
import com.example.live.model.response.ApiResponse;
import com.example.live.service.DebateService;
import org.springframework.web.bind.annotation.*;

/**
 * 辩论管理控制器
 */
@RestController
@RequestMapping("/api/admin/debate")
public class DebateController {

    private final DebateService debateService;

    public DebateController(DebateService debateService) {
        this.debateService = debateService;
    }

    @GetMapping
    public ApiResponse<Debate> getDebate() {
        return ApiResponse.success(debateService.getDebate());
    }

    @PutMapping
    public ApiResponse<Debate> updateDebate(@RequestBody Debate debate) {
        Debate updated = debateService.updateDebate(debate);
        return ApiResponse.success("辩论设置更新成功", updated);
    }
}