package com.selfdiscipline.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.selfdiscipline.entity.UserTask;
import com.selfdiscipline.mapper.UserTaskMapper;
import com.selfdiscipline.service.UserTaskService;
import org.springframework.stereotype.Service;

@Service
public class UserTaskServiceImpl extends ServiceImpl<UserTaskMapper, UserTask> implements UserTaskService {

    @Override
    public UserTask addUserTask(Long userId, Long taskId) {
        // 检查是否已存在
        UserTask existing = getUserTask(userId, taskId);
        if (existing != null) {
            throw new RuntimeException("用户已订阅该任务");
        }
        
        UserTask userTask = new UserTask();
        userTask.setUserId(userId);
        userTask.setTaskId(taskId);
        userTask.setStatus(1);
        
        save(userTask);
        return userTask;
    }

    @Override
    public boolean removeUserTask(Long userId, Long taskId) {
        UserTask userTask = getUserTask(userId, taskId);
        if (userTask == null) {
            throw new RuntimeException("用户未订阅该任务");
        }
        
        // 逻辑删除
        userTask.setStatus(0);
        return updateById(userTask);
    }

    @Override
    public UserTask getUserTask(Long userId, Long taskId) {
        return lambdaQuery()
                .eq(UserTask::getUserId, userId)
                .eq(UserTask::getTaskId, taskId)
                .one();
    }
}