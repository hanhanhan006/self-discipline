package com.selfdiscipline.controller;

import com.selfdiscipline.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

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

    @PostMapping("/chat/sync")
    public Result chatSync(@RequestBody Map<String, String> request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        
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
            return Result.error("AI服务调用失败：" + e.getMessage());
        }
    }

    @PostMapping("/chat/stream")
    public SseEmitter chatStream(@RequestBody Map<String, String> request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        
        SseEmitter emitter = new SseEmitter(120000L); // 2分钟超时
        
        executorService.execute(() -> {
            try {
                WebClient webClient = webClientBuilder.baseUrl(aiServiceUrl).build();
                
                Map<String, Object> body = Map.of(
                    "message", request.get("message"),
                    "sessionId", request.getOrDefault("sessionId", ""),
                    "userId", userId
                );
                
                webClient.post()
                    .uri("/api/internal/chat/stream")
                    .header("X-Internal-Token", internalToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToFlux(String.class)
                    .subscribe(
                        chunk -> {
                            try {
                                emitter.send(SseEmitter.event().data(chunk));
                            } catch (Exception e) {
                                emitter.completeWithError(e);
                            }
                        },
                        error -> emitter.completeWithError(error),
                        () -> emitter.complete()
                    );
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        });
        
        return emitter;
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
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        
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