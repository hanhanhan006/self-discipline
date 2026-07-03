package com.selfdiscipline.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.selfdiscipline.entity.Task;
import java.util.List;

public interface TaskService extends IService<Task> {
    List<Task> getTaskList(Long userId);
    Task getTaskDetail(Long taskId);
    Task createTask(Task task);
    Task updateTask(Long taskId, Task task);
    boolean deleteTask(Long taskId);
    List<Task> getTodayTasks(Long userId);
}