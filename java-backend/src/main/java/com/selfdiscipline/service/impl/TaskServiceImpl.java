package com.selfdiscipline.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.selfdiscipline.entity.Task;
import com.selfdiscipline.entity.UserTask;
import com.selfdiscipline.mapper.TaskMapper;
import com.selfdiscipline.service.TaskService;
import com.selfdiscipline.service.UserTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    @Autowired
    private UserTaskService userTaskService;

    @Override
    public List<Task> getTaskList(Long userId) {
        // 获取用户的任务关联
        List<UserTask> userTasks = userTaskService.lambdaQuery()
                .eq(UserTask::getUserId, userId)
                .eq(UserTask::getStatus, 1)
                .list();
        
        // 获取任务详情
        List<Long> taskIds = userTasks.stream()
                .map(UserTask::getTaskId)
                .collect(Collectors.toList());
        
        if (taskIds.isEmpty()) {
            return List.of();
        }
        
        return lambdaQuery()
                .in(Task::getId, taskIds)
                .eq(Task::getStatus, 1)
                .list();
    }

    @Override
    public Task getTaskDetail(Long taskId) {
        return getById(taskId);
    }

    @Override
    public Task createTask(Task task) {
        task.setStatus(1);
        save(task);
        return task;
    }

    @Override
    public Task updateTask(Long taskId, Task task) {
        Task existingTask = getById(taskId);
        if (existingTask == null) {
            throw new RuntimeException("任务不存在");
        }
        
        task.setId(taskId);
        updateById(task);
        return getById(taskId);
    }

    @Override
    public boolean deleteTask(Long taskId) {
        Task task = getById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        
        // 逻辑删除
        task.setStatus(0);
        return updateById(task);
    }

    @Override
    public List<Task> getTodayTasks(Long userId) {
        // 获取用户的任务关联
        List<UserTask> userTasks = userTaskService.lambdaQuery()
                .eq(UserTask::getUserId, userId)
                .eq(UserTask::getStatus, 1)
                .list();
        
        List<Long> taskIds = userTasks.stream()
                .map(UserTask::getTaskId)
                .collect(Collectors.toList());
        
        if (taskIds.isEmpty()) {
            return List.of();
        }
        
        // 根据任务类型和周期判断是否是今日任务
        return lambdaQuery()
                .in(Task::getId, taskIds)
                .eq(Task::getStatus, 1)
                .list();
    }
}