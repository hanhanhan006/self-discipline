package com.selfdiscipline.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.selfdiscipline.entity.PunchRecord;
import com.selfdiscipline.entity.Task;
import com.selfdiscipline.entity.UserTask;
import com.selfdiscipline.mapper.TaskMapper;
import com.selfdiscipline.service.PunchRecordService;
import com.selfdiscipline.service.TaskService;
import com.selfdiscipline.service.UserTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Autowired
    private UserTaskService userTaskService;

    @Autowired
    @Lazy
    private PunchRecordService punchRecordService;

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

        List<Task> tasks = lambdaQuery()
                .in(Task::getId, taskIds)
                .eq(Task::getStatus, 1)
                .list();

        // 批量查询所有任务最近365天的打卡记录，按taskId分组计算连续天数
        Map<Long, Integer> continuousMap = calculateTaskContinuousDays(userId, taskIds);
        tasks.forEach(t -> t.setContinuousDays(continuousMap.getOrDefault(t.getId(), 0)));

        return tasks;
    }

    /**
     * 批量计算每个任务的连续打卡天数
     * 规则：从今天往前推，该任务有打卡记录就算连续1天，断了就停
     */
    private Map<Long, Integer> calculateTaskContinuousDays(Long userId, List<Long> taskIds) {
        LocalDate today = LocalDate.now();
        String startDate = today.minusDays(365).format(DATE_FMT);
        String endDate = today.format(DATE_FMT);

        // 一次查询所有任务的打卡记录
        List<PunchRecord> records = punchRecordService.lambdaQuery()
                .eq(PunchRecord::getUserId, userId)
                .in(PunchRecord::getTaskId, taskIds)
                .ge(PunchRecord::getPunchDate, startDate)
                .le(PunchRecord::getPunchDate, endDate)
                .select(PunchRecord::getTaskId, PunchRecord::getPunchDate)
                .list();

        // 按taskId分组，收集每个任务的打卡日期集合
        Map<Long, Set<LocalDate>> taskDateMap = new HashMap<>();
        for (PunchRecord r : records) {
            if (r.getTaskId() == null || r.getPunchDate() == null) continue;
            try {
                LocalDate date = LocalDate.parse(r.getPunchDate(), DATE_FMT);
                taskDateMap.computeIfAbsent(r.getTaskId(), k -> new HashSet<>()).add(date);
            } catch (Exception ignored) {}
        }

        // 对每个任务计算连续天数
        Map<Long, Integer> result = new HashMap<>();
        for (Long taskId : taskIds) {
            Set<LocalDate> dates = taskDateMap.get(taskId);
            if (dates == null || dates.isEmpty()) {
                result.put(taskId, 0);
                continue;
            }
            int continuous = 0;
            LocalDate checkDate = today;
            while (dates.contains(checkDate)) {
                continuous++;
                checkDate = checkDate.minusDays(1);
                if (continuous > 365) break;
            }
            result.put(taskId, continuous);
        }
        return result;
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
