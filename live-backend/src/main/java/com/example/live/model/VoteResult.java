package com.example.live.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 投票结果模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoteResult {
    private Integer leftVotes;
    private Integer rightVotes;
    private Integer totalVotes;
    private Integer leftPercentage;
    private Integer rightPercentage;
}