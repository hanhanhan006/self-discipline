package com.selfdiscipline.controller;

import com.selfdiscipline.common.Result;
import com.selfdiscipline.entity.Task;
import com.selfdiscipline.service.PunchRecordService;
import com.selfdiscipline.service.TaskService;
import com.selfdiscipline.service.UserTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/task")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserTaskService userTaskService;

    @Autowired
    private PunchRecordService punchRecordService;

    private long resolveUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Long) {
            return (Long) auth.getPrincipal();
        }
        throw new RuntimeException("未登录或登录已过期");
    }

    @GetMapping("/list")
    public Result getTaskList() {
        long userId = resolveUserId();
        List<Task> tasks = taskService.getTaskList(userId);
        return Result.success(tasks);
    }

    @GetMapping("/detail/{id}")
    public Result getTaskDetail(@PathVariable Long id) {
        long userId = resolveUserId();
        Task task = taskService.getTaskDetail(id);
        if (task == null) {
            return Result.error("任务不存在");
        }
        if (!task.getCreatorId().equals(userId)) {
            return Result.error("无权查看他人任务");
        }
        return Result.success(task);
    }

    @PostMapping("/create")
    public Result createTask(@RequestBody Task task) {
        long userId = resolveUserId();
        task.setCreatorId(userId);
        Task createdTask = taskService.createTask(task);
        userTaskService.addUserTask(userId, createdTask.getId());
        return Result.success("创建成功", createdTask);
    }

    @PutMapping("/update/{id}")
    public Result updateTask(@PathVariable Long id, @RequestBody Task task) {
        long userId = resolveUserId();
        Task exist = taskService.getById(id);
        if (exist == null) {
            return Result.error("任务不存在");
        }
        if (!exist.getCreatorId().equals(userId)) {
            return Result.error("无权修改他人任务");
        }
        Task updatedTask = taskService.updateTask(id, task);
        return Result.success("更新成功", updatedTask);
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteTask(@PathVariable Long id) {
        long userId = resolveUserId();
        Task exist = taskService.getById(id);
        if (exist == null) {
            return Result.error("任务不存在");
        }
        if (!exist.getCreatorId().equals(userId)) {
            return Result.error("无权删除他人任务");
        }
        userTaskService.removeUserTask(userId, id);
        boolean success = taskService.deleteTask(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    @GetMapping("/today")
    public Result getTodayTasks() {
        long userId = resolveUserId();
        List<Task> tasks = taskService.getTodayTasks(userId);
        return Result.success(tasks);
    }

    @GetMapping("/stats")
    public Result getTaskStats(@RequestParam(defaultValue = "week") String range) {
        long userId = resolveUserId();
        // 委托给 PunchRecordService 的统计方法
        Map<String, Object> stats = punchRecordService.getPunchStats(userId, range);
        return Result.success(stats);
    }
}
