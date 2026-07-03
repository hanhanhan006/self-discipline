package com.selfdiscipline.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.selfdiscipline.entity.UserTask;

public interface UserTaskService extends IService<UserTask> {
    UserTask addUserTask(Long userId, Long taskId);
    boolean removeUserTask(Long userId, Long taskId);
    UserTask getUserTask(Long userId, Long taskId);
}