package com.example.live.config;

import com.example.live.model.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Mock数据配置类
 */
@Configuration
public class MockDataConfig {

    @Bean
    public List<User> mockUsers() {
        return Arrays.asList(
                User.builder()
                        .id("owaF-13Ueukqwd_EFJqS-jDTI9-U")
                        .nickName("微信用户")
                        .avatarUrl("https://thirdwx.qlogo.cn/mmopen/vi_32/POgEwh4mIHO4nibH0KlMECNjjGxQUq24ZEaGT4poC6icRiccVGKSyXwibcPq4BWmiaIGuG1icwxaQX6grC9VemZoJ8rg/132")
                        .createdAt(LocalDateTime.parse("2025-11-17T07:06:24"))
                        .updatedAt(LocalDateTime.parse("2025-11-17T07:06:24"))
                        .totalVotes(0)
                        .joinedDebates(0)
                        .status("active")
                        .build(),
                User.builder()
                        .id("user-002")
                        .nickName("辩论爱好者")
                        .avatarUrl("https://thirdwx.qlogo.cn/mmopen/vi_32/Q0j4TwGTfTIRibVE9ibHJqF1RiaO1GqibG4icG1icwxaQX6grC9VemZoJ8rg/132")
                        .createdAt(LocalDateTime.parse("2025-11-18T10:30:00"))
                        .updatedAt(LocalDateTime.parse("2025-11-18T10:30:00"))
                        .totalVotes(15)
                        .joinedDebates(3)
                        .status("active")
                        .build(),
                User.builder()
                        .id("user-003")
                        .nickName("理性思考者")
                        .avatarUrl("https://thirdwx.qlogo.cn/mmopen/vi_32/Q0j4TwGTfTIRibVE9ibHJqF1RiaO1GqibG4icG1icwxaQX6grC9VemZoJ8rg/132")
                        .createdAt(LocalDateTime.parse("2025-11-19T14:20:00"))
                        .updatedAt(LocalDateTime.parse("2025-11-19T14:20:00"))
                        .totalVotes(23)
                        .joinedDebates(5)
                        .status("active")
                        .build()
        );
    }

    @Bean
    public List<Stream> mockStreams() {
        return Arrays.asList(
                Stream.builder()
                        .id("stream-001")
                        .name("主直播流")
                        .url("http://192.168.31.189:8086/live/main.stream")
                        .type("hls")
                        .enabled(true)
                        .description("主要的直播流")
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build(),
                Stream.builder()
                        .id("stream-002")
                        .name("备用直播流")
                        .url("http://192.168.31.189:8086/live/backup.stream")
                        .type("rtmp")
                        .enabled(false)
                        .description("备用直播流")
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build(),
                Stream.builder()
                        .id("stream-003")
                        .name("测试直播流")
                        .url("http://192.168.31.189:8086/live/test.stream")
                        .type("hls")
                        .enabled(true)
                        .description("测试用直播流")
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build()
        );
    }

    @Bean
    public Debate mockDebate() {
        return Debate.builder()
                .id("debate-default-001")
                .title("如果有一个能一键消除痛苦的按钮，你会按吗？")
                .description("这是一个关于痛苦、成长与人性选择的深度辩论")
                .leftTitle("正方：应该按下按钮")
                .rightTitle("反方：不应该按下按钮")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Bean
    public VoteResult mockVoteResult() {
        return VoteResult.builder()
                .leftVotes(156)
                .rightVotes(142)
                .totalVotes(298)
                .leftPercentage(52)
                .rightPercentage(48)
                .build();
    }

    @Bean
    public LiveSchedule mockLiveSchedule() {
        return LiveSchedule.builder()
                .scheduledStartTime(null)
                .scheduledEndTime(null)
                .streamId(null)
                .debateId(null)
                .isScheduled(false)
                .build();
    }

    @Bean
    public List<AIContent> mockAIContent() {
        List<AIContent> contents = new ArrayList<>();
        
        // 生成多条AI辩论内容
        String[] leftContents = {
                "痛苦是人生成长的必要经历，消除痛苦会让我们失去学习和成长的机会。",
                "经历痛苦可以帮助我们建立更强大的心理韧性，让我们在面对未来挑战时更加坚强。",
                "痛苦往往伴随着深刻的人生体验和领悟，这些是无法通过其他方式获得的。",
                "克服困难和痛苦的过程本身就是一种宝贵的财富，塑造了我们的品格。"
        };
        
        String[] rightContents = {
                "如果痛苦可以被消除，为什么不呢？减轻人类的苦难是科技进步的目标之一。",
                "长期的痛苦会对身心健康造成严重损害，消除痛苦可以提高生活质量。",
                "有些痛苦是毫无意义的，比如疾病带来的痛苦，消除它们只会让世界变得更美好。",
                "消除痛苦并不意味着消除所有挑战，我们仍然可以在没有痛苦的情况下成长。"
        };

        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        long baseTime = System.currentTimeMillis();

        for (int i = 0; i < leftContents.length; i++) {
            contents.add(AIContent.builder()
                    .id(UUID.randomUUID().toString())
                    .debateId("debate-default-001")
                    .content(leftContents[i])
                    .side("left")
                    .timestamp(baseTime - (long) i * 300000)
                    .comments(generateComments())
                    .likes((int) (Math.random() * 50))
                    .confidence(0.85 + Math.random() * 0.14)
                    .statistics(Statistics.builder()
                            .views((int) (Math.random() * 200))
                            .likes((int) (Math.random() * 50))
                            .comments((int) (Math.random() * 20))
                            .build())
                    .build());

            contents.add(AIContent.builder()
                    .id(UUID.randomUUID().toString())
                    .debateId("debate-default-001")
                    .content(rightContents[i])
                    .side("right")
                    .timestamp(baseTime - (long) i * 280000)
                    .comments(generateComments())
                    .likes((int) (Math.random() * 50))
                    .confidence(0.85 + Math.random() * 0.14)
                    .statistics(Statistics.builder()
                            .views((int) (Math.random() * 200))
                            .likes((int) (Math.random() * 50))
                            .comments((int) (Math.random() * 20))
                            .build())
                    .build());
        }

        return contents;
    }

    private List<Comment> generateComments() {
        List<Comment> comments = new ArrayList<>();
        String[] userNames = {"匿名用户", "热心观众", "辩论达人", "理性分析"};
        String[] contents = {
                "说得好！",
                "我同意这个观点",
                "有道理",
                "值得深思",
                "不同意，我觉得..."
        };

        int count = (int) (Math.random() * 5);
        for (int i = 0; i < count; i++) {
            comments.add(Comment.builder()
                    .commentId(UUID.randomUUID().toString())
                    .userId("user-" + (int) (Math.random() * 10))
                    .nickname(userNames[(int) (Math.random() * userNames.length)])
                    .avatar("👤")
                    .content(contents[(int) (Math.random() * contents.length)])
                    .likes((int) (Math.random() * 10))
                    .timestamp(LocalDateTime.now().minusMinutes((long) (Math.random() * 60)).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                    .build());
        }

        return comments;
    }

    @Bean
    public Statistics mockStatistics() {
        List<DailyStat> dailyStats = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (int i = 6; i >= 0; i--) {
            LocalDateTime date = now.minusDays(i);
            dailyStats.add(DailyStat.builder()
                    .date(date.format(DateTimeFormatter.ISO_LOCAL_DATE))
                    .votes((int) (Math.random() * 100))
                    .users((int) (Math.random() * 50))
                    .views((int) (Math.random() * 500))
                    .build());
        }

        return Statistics.builder()
                .totalVotes(1580)
                .totalUsers(120)
                .dailyStats(dailyStats)
                .build();
    }
}