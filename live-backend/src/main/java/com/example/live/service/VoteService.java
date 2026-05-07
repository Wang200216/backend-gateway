package com.example.live.service;

import com.example.live.model.VoteResult;
import org.springframework.stereotype.Service;

/**
 * 投票服务
 */
@Service
public class VoteService {

    private VoteResult voteResult;

    public VoteService(VoteResult voteResult) {
        this.voteResult = voteResult;
    }

    public VoteResult getVotes() {
        int total = voteResult.getLeftVotes() + voteResult.getRightVotes();
        int leftPercentage = total > 0 ? (int) Math.round((double) voteResult.getLeftVotes() / total * 100) : 50;
        int rightPercentage = total > 0 ? (int) Math.round((double) voteResult.getRightVotes() / total * 100) : 50;

        return VoteResult.builder()
                .leftVotes(voteResult.getLeftVotes())
                .rightVotes(voteResult.getRightVotes())
                .totalVotes(total)
                .leftPercentage(leftPercentage)
                .rightPercentage(rightPercentage)
                .build();
    }

    public VoteResult updateVotes(Integer leftVotes, Integer rightVotes) {
        if (leftVotes != null && leftVotes >= 0) {
            voteResult.setLeftVotes(leftVotes);
        }
        if (rightVotes != null && rightVotes >= 0) {
            voteResult.setRightVotes(rightVotes);
        }
        return getVotes();
    }

    public VoteResult resetVotes() {
        voteResult.setLeftVotes(0);
        voteResult.setRightVotes(0);
        return getVotes();
    }

    public VoteResult addVote(String side) {
        if ("left".equalsIgnoreCase(side)) {
            voteResult.setLeftVotes(voteResult.getLeftVotes() + 1);
        } else if ("right".equalsIgnoreCase(side)) {
            voteResult.setRightVotes(voteResult.getRightVotes() + 1);
        }
        return getVotes();
    }
}