package com.example.live.controller;

import com.example.live.model.VoteResult;
import com.example.live.model.response.ApiResponse;
import com.example.live.service.VoteService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 投票管理控制器
 */
@RestController
@RequestMapping("/api/admin/votes")
public class VoteController {

    private final VoteService voteService;

    public VoteController(VoteService voteService) {
        this.voteService = voteService;
    }

    @GetMapping
    public ApiResponse<VoteResult> getVotes() {
        return ApiResponse.success(voteService.getVotes());
    }

    @PutMapping
    public ApiResponse<VoteResult> updateVotes(@RequestBody Map<String, Integer> body) {
        Integer leftVotes = body.get("leftVotes");
        Integer rightVotes = body.get("rightVotes");

        if (leftVotes != null && leftVotes < 0) {
            return ApiResponse.error("leftVotes 不能为负数");
        }
        if (rightVotes != null && rightVotes < 0) {
            return ApiResponse.error("rightVotes 不能为负数");
        }

        VoteResult result = voteService.updateVotes(leftVotes, rightVotes);
        return ApiResponse.success("票数更新成功", result);
    }

    @PostMapping("/reset")
    public ApiResponse<VoteResult> resetVotes() {
        VoteResult result = voteService.resetVotes();
        return ApiResponse.success("票数已重置", result);
    }
}