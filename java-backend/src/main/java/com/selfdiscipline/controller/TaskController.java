package com.selfdiscipline.controller;

import com.selfdiscipline.common.Result;
import com.selfdiscipline.entity.Task;
import com.selfdiscipline.entity.UserTask;
import com.selfdiscipline.service.TaskService;
import com.selfdiscipline.service.UserTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/task")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserTaskService userTaskService;

    @GetMapping("/list")
    public Result getTaskList() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        
        List<Task> tasks = taskService.getTaskList(userId);
        return Result.success(tasks);
    }

    @GetMapping("/detail/{id}")
    public Result getTaskDetail(@PathVariable Long id) {
        Task task = taskService.getTaskDetail(id);
        if (task == null) {
            return Result.error("任务不存在");
        }
        return Result.success(task);
    }

    @PostMapping("/create")
    public Result createTask(@RequestBody Task task) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        
        task.setCreatorId(userId);
        Task createdTask = taskService.createTask(task);
        
        // 自动订阅任务
        userTaskService.addUserTask(userId, createdTask.getId());
        
        return Result.success("创建成功", createdTask);
    }

    @PutMapping("/update/{id}")
    public Result updateTask(@PathVariable Long id, @RequestBody Task task) {
        Task updatedTask = taskService.updateTask(id, task);
        return Result.success("更新成功", updatedTask);
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteTask(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        
        // 取消订阅
        userTaskService.removeUserTask(userId, id);
        
        // 删除任务
        boolean success = taskService.deleteTask(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    @GetMapping("/today")
    public Result getTodayTasks() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        
        List<Task> tasks = taskService.getTodayTasks(userId);
        return Result.success(tasks);
    }

    @GetMapping("/stats")
    public Result getTaskStats() {
        // TODO: 实现任务统计逻辑
        return Result.success("统计功能待实现");
    }
}