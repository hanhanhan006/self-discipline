package com.selfdiscipline.controller;

import com.selfdiscipline.common.Result;
import com.selfdiscipline.entity.AiChatHistory;
import com.selfdiscipline.entity.ChatSession;
import com.selfdiscipline.service.AiChatHistoryService;
import com.selfdiscipline.service.ChatSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ai/chat")
public class ChatController {

    @Autowired
    private ChatSessionService chatSessionService;

    @Autowired
    private AiChatHistoryService aiChatHistoryService;

    private long getUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Long) {
            return (Long) authentication.getPrincipal();
        }
        return 0L;
    }

    @PostMapping("/session/create")
    public Result createSession(@RequestBody Map<String, String> request) {
        long userId = getUserId();
        String title = request.getOrDefault("title", "新对话");
        ChatSession session = chatSessionService.createSession(userId, title);
        return Result.success(session);
    }

    @GetMapping("/session/list")
    public Result listSessions() {
        long userId = getUserId();
        List<ChatSession> sessions = chatSessionService.listSessions(userId);
        return Result.success(sessions);
    }

    @DeleteMapping("/session/{sessionId}")
    public Result deleteSession(@PathVariable String sessionId) {
        long userId = getUserId();
        boolean ok = chatSessionService.deleteSession(sessionId, userId);
        return ok ? Result.success("删除成功", null) : Result.error("删除失败");
    }

    @PostMapping("/session/{sessionId}/message/save")
    public Result saveMessage(@PathVariable String sessionId, @RequestBody Map<String, String> request) {
        long userId = getUserId();
        String role = request.get("role");
        String content = request.get("content");
        aiChatHistoryService.saveMessage(userId, sessionId, role, content);
        // 有新消息时刷新会话活跃时间，保证最新会话排在最前
        chatSessionService.touchSession(sessionId, userId);
        return Result.success("保存成功", null);
    }

    @GetMapping("/session/{sessionId}/messages")
    public Result getMessages(@PathVariable String sessionId) {
        long userId = getUserId();
        List<AiChatHistory> messages = aiChatHistoryService.getMessages(userId, sessionId);
        return Result.success(messages);
    }

    @PutMapping("/session/{sessionId}/title")
    public Result updateSessionTitle(@PathVariable String sessionId, @RequestBody Map<String, String> request) {
        long userId = getUserId();
        String title = request.get("title");
        boolean ok = chatSessionService.updateSessionTitle(sessionId, userId, title);
        return ok ? Result.success("更新成功", null) : Result.error("更新失败");
    }
}
