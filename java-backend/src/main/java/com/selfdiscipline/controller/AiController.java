package com.selfdiscipline.controller;

import com.selfdiscipline.common.Result;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/ai")
public class AiController {

    @Value("${python-ai-service.url}")
    private String aiServiceUrl;

    @Value("${python-ai-service.token}")
    private String internalToken;

    @Autowired
    private WebClient.Builder webClientBuilder;

    private final ExecutorService executorService = Executors.newCachedThreadPool();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private long getUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Long) {
            return (Long) authentication.getPrincipal();
        }
        return 0L;
    }

    @PostMapping("/chat/sync")
    public Result chatSync(@RequestBody Map<String, String> request) {
        long userId = getUserId();
        
        try {
            WebClient webClient = webClientBuilder.baseUrl(aiServiceUrl).build();
            
            Map<String, Object> body = Map.of(
                "message", request.get("message"),
                "sessionId", request.getOrDefault("sessionId", ""),
                "userId", userId
            );
            
            String response = webClient.post()
                .uri("/api/internal/chat/sync")
                .header("X-Internal-Token", internalToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .block();
            
            return Result.success(response);
        } catch (Exception e) {
            // Python AI 服务未运行时降级为本地模拟回复
            return Result.success(generateMockReply(request.get("message")));
        }
    }

    @PostMapping("/knowledge/query")
    public Result knowledgeQuery(@RequestBody Map<String, String> request) {
        long userId = getUserId();
        try {
            WebClient webClient = webClientBuilder.baseUrl(aiServiceUrl).build();
            String response = webClient.post()
                .uri("/api/internal/rag/query")
                .header("X-Internal-Token", internalToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of(
                    "question", request.getOrDefault("question", ""),
                    "userId", userId,
                    "knowledgeBaseId", "default"
                ))
                .retrieve()
                .bodyToMono(String.class)
                .timeout(java.time.Duration.ofSeconds(120))
                .block();
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("知识库问答失败：" + e.getMessage());
        }
    }

    @PostMapping("/chat/stream")
    public SseEmitter chatStream(@RequestBody Map<String, String> request) {
        long userId;
        try {
            userId = Long.parseLong(request.getOrDefault("userId", "0"));
        } catch (NumberFormatException e) {
            userId = 0L;
        }
        if (userId <= 0) {
            userId = getUserId();
        }
        final long finalUserId = userId;

        SseEmitter emitter = new SseEmitter(120000L);
        emitter.onTimeout(() -> emitter.complete());
        emitter.onError(t -> emitter.complete());

        Map<String, Object> body = Map.of(
            "message", request.get("message"),
            "sessionId", request.getOrDefault("sessionId", ""),
            "userId", finalUserId
        );

        executorService.execute(() -> {
            BufferedReader reader = null;
            java.net.HttpURLConnection conn = null;
            try {
                String bodyJson = objectMapper.writeValueAsString(body);
                java.net.URL url = new java.net.URL(aiServiceUrl + "/api/internal/chat/stream");
                conn = (java.net.HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("X-Internal-Token", internalToken);
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(120000);

                try (java.io.OutputStream os = conn.getOutputStream()) {
                    os.write(bodyJson.getBytes(StandardCharsets.UTF_8));
                    os.flush();
                }

                int status = conn.getResponseCode();
                if (status != 200) {
                    sendMockReply(emitter, request.get("message"));
                    return;
                }

                reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));

                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty() || "[DONE]".equals(trimmed)) {
                        continue;
                    }
                    String content = trimmed;
                    try {
                        JsonNode json = objectMapper.readTree(trimmed);
                        if (json.has("content")) {
                            content = json.get("content").asText();
                        }
                    } catch (Exception ignored) {}
                    if (!content.isEmpty()) {
                        emitter.send(SseEmitter.event().data(content));
                    }
                }
                emitter.send(SseEmitter.event().data("[DONE]"));
                emitter.complete();

            } catch (Exception e) {
                sendMockReply(emitter, request.get("message"));
            } finally {
                if (reader != null) {
                    try { reader.close(); } catch (Exception ignored) {}
                }
                if (conn != null) {
                    conn.disconnect();
                }
            }
        });

        return emitter;
    }

    private void sendMockReply(SseEmitter emitter, String userMessage) {
        try {
            String mockReply = generateMockReply(userMessage);
            for (int i = 0; i < mockReply.length(); i += 3) {
                int end = Math.min(i + 3, mockReply.length());
                String chunk = mockReply.substring(i, end);
                emitter.send(SseEmitter.event().data(chunk));
                Thread.sleep(30);
            }
            emitter.send(SseEmitter.event().data("[DONE]"));
            emitter.complete();
        } catch (Exception ex) {
            try {
                emitter.send(SseEmitter.event().data("[DONE]"));
            } catch (Exception ignored) {}
            emitter.complete();
        }
    }
    
    /** 简易 JSON 字符串转义 */
    private String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
    
    /** 本地模拟 AI 回复（当 Python AI 服务不可用时） */
    private String generateMockReply(String userMessage) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            return "你好！我是你的自律助手 🌟 我可以帮你制定自律计划、分析打卡数据、提供学习建议。有什么想聊的吗？";
        }
        String msg = userMessage.toLowerCase().trim();
        
        // 问候语
        if (msg.equals("你好") || msg.equals("hi") || msg.equals("hello") || msg.equals("嗨")
            || msg.equals("hey") || msg.equals("在吗") || msg.equals("你是谁")
            || msg.startsWith("你好") || msg.startsWith("hi ") || msg.startsWith("hello ")) {
            return "你好！👋 我是你的自律助手，很高兴见到你！\n\n" +
                   "我可以帮你：\n" +
                   "- 📋 制定个性化的学习/作息计划\n" +
                   "- ⏰ 追踪时间分配，发现时间黑洞\n" +
                   "- 📊 分析你的打卡数据和完成情况\n" +
                   "- 💪 提供可执行的具体建议\n\n" +
                   "有什么我可以帮你的吗？";
        }
        
        if (msg.contains("计划") || msg.contains("计划") || msg.contains("plan")) {
            return "📋 **为你生成的自律计划**\n\n" +
                   "### 每日安排\n" +
                   "- **晨间（6:00-8:00）**：早读打卡 20分 + 运动打卡 10分\n" +
                   "- **上午（9:00-12:00）**：学习任务打卡 ×3，每项 20分\n" +
                   "- **下午（14:00-17:00）**：自习打卡 + 复盘打卡\n" +
                   "- **晚间（19:00-21:00）**：晚自习打卡 + 阅读打卡\n" +
                   "- **睡前（22:00前）**：早睡打卡 15分\n\n" +
                   "💡 *连续打卡 7 天可获得 +10% 积分加成，坚持 30 天额外 +20%*\n\n" +
                   "加油！每一次打卡都是对自己的承诺 ✨";
        }
        
        if (msg.contains("分析") || msg.contains("情况") || msg.contains("report")) {
            return "📊 **最近任务完成情况分析**\n\n" +
                   "- ✅ 已完成任务：根据你近期的打卡记录统计\n" +
                   "- ⏳ 完成率：请查看[统计数据页](/statistics)获取详细图表\n" +
                   "- 🔥 连续打卡天数：请关注首页展示\n\n" +
                   "💡 **建议：**\n" +
                   "- 每天完成 3-5 个任务即可保持良好节奏\n" +
                   "- 周末可以适当放松，但保持最低 1-2 个任务的打卡频率\n" +
                   "- 利用连续打卡加成机制，坚持 7 天以上可以获得更多积分";
        }
        
        if (msg.contains("鼓励") || msg.contains("鼓励") || msg.contains("加油")) {
            return "💪 **给你满满正能量！**\n\n" +
                   "你知道吗？每一个伟大的改变都始于小小的行动。\n\n" +
                   "你已经在路上了！每次打卡都是在向更好的自己迈进一步。即使今天只完成了一个小任务，那也值得为自己鼓掌 🎉\n\n" +
                   "*记住：自律不是束缚，而是给自己更多的选择权。*" +
                   "\n\n加油！你一定可以的 ✨";
        }
        
        // 通用回复
        return "🤔 **让我想想...**\n\n" +
               "关于「" + userMessage + "」这个问题，我给你一些建议：\n\n" +
               "1. **明确目标**：先设定一个清晰可量化的目标\n" +
               "2. **拆解任务**：把大目标拆成每天可以执行的小任务\n" +
               "3. **持续打卡**：在系统中建立任务卡，每完成一次就打卡\n" +
               "4. **定期复盘**：每周回顾一下自己的进度和收获\n" +
               "5. **灵活调整**：根据实际情况调整任务难度和时间安排\n\n" +
               "需要我帮你生成一份详细的计划吗？你可以直接告诉我关键词 ✨";
    }

    @PostMapping("/plan/generate")
    public Result generatePlan(@RequestBody Map<String, String> request) {
        try {
            WebClient webClient = webClientBuilder.baseUrl(aiServiceUrl).build();
            
            Map<String, Object> body = Map.of(
                "keywords", request.get("keywords")
            );
            
            Object response = webClient.post()
                .uri("/api/internal/plan/generate")
                .header("X-Internal-Token", internalToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Object.class)
                .block();
            
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("AI计划生成失败：" + e.getMessage());
        }
    }

    @PostMapping("/report/generate")
    public Result generateReport() {
        long userId = getUserId();
        
        try {
            WebClient webClient = webClientBuilder.baseUrl(aiServiceUrl).build();
            
            Map<String, Object> body = Map.of("userId", userId);
            
            Object response = webClient.post()
                .uri("/api/internal/report/generate")
                .header("X-Internal-Token", internalToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Object.class)
                .block();
            
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("AI报告生成失败：" + e.getMessage());
        }
    }
}