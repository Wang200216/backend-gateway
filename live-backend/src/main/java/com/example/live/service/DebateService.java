package com.example.live.service;

import com.example.live.model.Debate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 辩论服务
 */
@Service
public class DebateService {

    private Debate debate;

    public DebateService(Debate debate) {
        this.debate = debate;
    }

    public Debate getDebate() {
        return debate;
    }

    public Debate updateDebate(Debate debate) {
        this.debate = Debate.builder()
                .id(this.debate.getId())
                .title(debate.getTitle() != null ? debate.getTitle() : this.debate.getTitle())
                .description(debate.getDescription() != null ? debate.getDescription() : this.debate.getDescription())
                .leftTitle(debate.getLeftTitle() != null ? debate.getLeftTitle() : this.debate.getLeftTitle())
                .rightTitle(debate.getRightTitle() != null ? debate.getRightTitle() : this.debate.getRightTitle())
                .createdAt(this.debate.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();
        return this.debate;
    }
}