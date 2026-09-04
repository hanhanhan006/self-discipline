package com.selfdiscipline.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.selfdiscipline.entity.AiChatHistory;
import com.selfdiscipline.mapper.AiChatHistoryMapper;
import com.selfdiscipline.service.AiChatHistoryService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AiChatHistoryServiceImpl extends ServiceImpl<AiChatHistoryMapper, AiChatHistory> implements AiChatHistoryService {

    @Override
    public void saveMessage(Long userId, String sessionId, String role, String content) {
        AiChatHistory history = new AiChatHistory();
        history.setUserId(userId);
        history.setSessionId(sessionId);
        history.setRole(role);
        history.setContent(content);
        save(history);
    }

    @Override
    public List<AiChatHistory> getMessages(Long userId, String sessionId) {
        return lambdaQuery()
                .eq(AiChatHistory::getUserId, userId)
                .eq(AiChatHistory::getSessionId, sessionId)
                .orderByAsc(AiChatHistory::getCreatedAt)
                .list();
    }
}
