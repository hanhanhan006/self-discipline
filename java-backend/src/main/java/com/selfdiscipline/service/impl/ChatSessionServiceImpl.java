package com.selfdiscipline.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.selfdiscipline.entity.ChatSession;
import com.selfdiscipline.mapper.ChatSessionMapper;
import com.selfdiscipline.service.ChatSessionService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ChatSessionServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession> implements ChatSessionService {

    @Override
    public ChatSession createSession(Long userId, String title) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setTitle(title != null ? title : "新对话");
        save(session);
        return session;
    }

    @Override
    public List<ChatSession> listSessions(Long userId) {
        return lambdaQuery()
                .eq(ChatSession::getUserId, userId)
                .orderByDesc(ChatSession::getUpdatedAt)
                .list();
    }

    @Override
    public boolean deleteSession(String sessionId, Long userId) {
        return lambdaUpdate()
                .eq(ChatSession::getId, sessionId)
                .eq(ChatSession::getUserId, userId)
                .remove();
    }

    @Override
    public boolean updateSessionTitle(String sessionId, Long userId, String title) {
        return lambdaUpdate()
                .eq(ChatSession::getId, sessionId)
                .eq(ChatSession::getUserId, userId)
                .set(ChatSession::getTitle, title)
                .set(ChatSession::getUpdatedAt, java.time.LocalDateTime.now())
                .update();
    }

    @Override
    public boolean touchSession(String sessionId, Long userId) {
        return lambdaUpdate()
                .eq(ChatSession::getId, sessionId)
                .eq(ChatSession::getUserId, userId)
                .set(ChatSession::getUpdatedAt, java.time.LocalDateTime.now())
                .update();
    }
}
