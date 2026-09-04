package com.selfdiscipline.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.selfdiscipline.entity.ChatSession;

public interface ChatSessionService extends IService<ChatSession> {
    ChatSession createSession(Long userId, String title);
    java.util.List<ChatSession> listSessions(Long userId);
    boolean deleteSession(String sessionId, Long userId);
    boolean updateSessionTitle(String sessionId, Long userId, String title);
    boolean touchSession(String sessionId, Long userId);
}
