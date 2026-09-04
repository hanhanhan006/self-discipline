package com.selfdiscipline.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.selfdiscipline.entity.AiChatHistory;
import java.util.List;

public interface AiChatHistoryService extends IService<AiChatHistory> {
    void saveMessage(Long userId, String sessionId, String role, String content);
    List<AiChatHistory> getMessages(Long userId, String sessionId);
}
