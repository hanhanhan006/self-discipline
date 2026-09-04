package com.selfdiscipline.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.selfdiscipline.entity.PunchRecord;
import com.selfdiscipline.entity.Task;
import com.selfdiscipline.entity.User;
import com.selfdiscipline.entity.UserTask;
import com.selfdiscipline.mapper.PunchRecordMapper;
import com.selfdiscipline.service.PunchRecordService;
import com.selfdiscipline.service.TaskService;
import com.selfdiscipline.service.UserService;
import com.selfdiscipline.service.UserTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PunchRecordServiceImpl extends ServiceImpl<PunchRecordMapper, PunchRecord> implements PunchRecordService {

    @Autowired
    private UserTaskService userTaskService;

    @Autowired
    private UserService userService;

    @Autowired
    private TaskService taskService;

    /** 日期格式 */
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // ======================== 核心打卡逻辑 ========================

    @Override
    @Transactional
    public PunchRecord punch(Long userId, Long taskId, PunchRecord record) {
        // 1. 检查用户是否订阅了该任务
        UserTask userTask = userTaskService.getUserTask(userId, taskId);
        if (userTask == null || userTask.getStatus() != 1) {
            throw new RuntimeException("你还没有订阅这个任务，请先在任务页添加");
        }

        // 2. 检查今天是否已经对该任务打过卡
        String today = LocalDate.now().format(DATE_FMT);
        long alreadyCount = lambdaQuery()
                .eq(PunchRecord::getUserId, userId)
                .eq(PunchRecord::getTaskId, taskId)
                .eq(PunchRecord::getPunchDate, today)
                .count();
        if (alreadyCount > 0) {
            throw new RuntimeException("今天已经打卡过了，明天再来吧！");
        }

        // 3. 获取任务信息，计算积分
        Task task = taskService.getById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        int baseScore = task.getWeight() != null ? task.getWeight() : 10;

        // 4. 获取用户当前连续天数，计算加成
        User user = userService.getById(userId);
        int currentStreak = user != null ? user.getContinuousDays() : 0;
        double bonusRate = calculateBonusRate(currentStreak);
        int finalScore = (int) Math.round(baseScore * (1 + bonusRate));

        // 5. 创建打卡记录
        record.setUserId(userId);
        record.setTaskId(taskId);
        record.setUserTaskId(userTask.getId());
        record.setPunchDate(today);
        record.setPunchTime(LocalDateTime.now());
        record.setPunchType(0);       // 正常打卡
        record.setStatus(1);           // 自动审核通过（学生自打卡默认通过）
        record.setScoreEarned(finalScore);

        save(record);

        // 6. 更新用户总积分
        if (user != null) {
            user.setTotalScore(user.getTotalScore() + finalScore);
        }

        // 7. 重新计算并更新连续打卡天数
        int newContinuousDays = calculateRealContinuousDays(userId);
        if (user != null) {
            user.setContinuousDays(newContinuousDays);
            if (newContinuousDays > user.getMaxContinuousDays()) {
                user.setMaxContinuousDays(newContinuousDays);
            }
            userService.updateById(user);
        }

        return record;
    }

    // ======================== 连续加成计算 ========================

    /**
     * 根据当前连续天数计算加成比例
     * 连续 ≥7 天：+10%
     * 连续 ≥30 天：+20%
     */
    public static double calculateBonusRate(int continuousDays) {
        if (continuousDays >= 30) return 0.20;
        if (continuousDays >= 7) return 0.10;
        return 0.0;
    }

    /**
     * 返回加成描述文字（供前端展示）
     */
    public static String getBonusDescription(int continuousDays) {
        if (continuousDays >= 30) return "连续30天加成 +20% 🔥";
        if (continuousDays >= 7) return "连续7天加成 +10% ⚡";
        return "暂无加成";
    }

    // ======================== 真实连续天数计算 ========================

    /**
     * 基于实际打卡记录计算连续打卡天数
     * 规则：从今天往前推，只要有任何打卡记录的日期就算连续 1 天
     */
    private int calculateRealContinuousDays(Long userId) {
        LocalDate today = LocalDate.now();

        // 查询最近 365 天内用户有打卡记录的所有日期（去重）
        List<PunchRecord> recentRecords = lambdaQuery()
                .eq(PunchRecord::getUserId, userId)
                .ge(PunchRecord::getPunchDate, today.minusDays(365).format(DATE_FMT))
                .le(PunchRecord::getPunchDate, today.format(DATE_FMT))
                .select(PunchRecord::getPunchDate)
                .list();

        // 提取有打卡记录的日期集合
        Set<LocalDate> punchDates = recentRecords.stream()
                .map(r -> LocalDate.parse(r.getPunchDate(), DATE_FMT))
                .collect(Collectors.toSet());

        // 从今天往前逐日检查连续性
        int continuous = 0;
        LocalDate checkDate = today;
        while (punchDates.contains(checkDate)) {
            continuous++;
            checkDate = checkDate.minusDays(1);
            // 安全边界：最多查 365 天
            if (continuous > 365) break;
        }

        return continuous;
    }

    // ======================== 记录查询 ========================

    @Override
    public List<PunchRecord> getRecords(Long userId, String startDate, String endDate) {
        List<PunchRecord> records = lambdaQuery()
                .eq(PunchRecord::getUserId, userId)
                .ge(startDate != null && !startDate.isEmpty(), PunchRecord::getPunchDate, startDate)
                .le(endDate != null && !endDate.isEmpty(), PunchRecord::getPunchDate, endDate)
                .orderByDesc(PunchRecord::getPunchTime)
                .list();

        // 批量查询关联任务，填充 taskTypeId 和 taskName
        if (!records.isEmpty()) {
            Set<Long> taskIds = records.stream()
                    .map(PunchRecord::getTaskId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            if (!taskIds.isEmpty()) {
                List<Task> tasks = taskService.listByIds(taskIds);
                Map<Long, Task> taskMap = tasks.stream()
                        .collect(Collectors.toMap(Task::getId, t -> t, (a, b) -> a));
                records.forEach(r -> {
                    Task task = taskMap.get(r.getTaskId());
                    if (task != null) {
                        r.setTaskTypeId(task.getTaskTypeId());
                        r.setTaskName(task.getTaskName());
                    }
                });
            }
        }
        return records;
    }

    @Override
    public List<PunchRecord> getTodayRecords(Long userId) {
        String today = LocalDate.now().format(DATE_FMT);
        List<PunchRecord> records = lambdaQuery()
                .eq(PunchRecord::getUserId, userId)
                .eq(PunchRecord::getPunchDate, today)
                .orderByDesc(PunchRecord::getPunchTime)
                .list();
        // 填充任务类型和名称
        if (records != null && !records.isEmpty()) {
            List<Long> taskIds = records.stream()
                    .map(PunchRecord::getTaskId)
                    .filter(id -> id != null)
                    .distinct()
                    .collect(Collectors.toList());
            if (!taskIds.isEmpty()) {
                List<Task> tasks = taskService.listByIds(taskIds);
                Map<Long, Task> taskMap = tasks.stream()
                        .collect(Collectors.toMap(Task::getId, t -> t, (a, b) -> a));
                records.forEach(r -> {
                    Task task = taskMap.get(r.getTaskId());
                    if (task != null) {
                        r.setTaskTypeId(task.getTaskTypeId());
                        r.setTaskName(task.getTaskName());
                    }
                });
            }
        }
        return records;
    }

    // ======================== 审核（保留兼容）========================

    @Override
    @Transactional
    public PunchRecord review(Long recordId, Long reviewerId, Integer status, String remark) {
        PunchRecord record = getById(recordId);
        if (record == null) {
            throw new RuntimeException("打卡记录不存在");
        }

        record.setStatus(status);
        record.setReviewerId(reviewerId);
        record.setReviewRemark(remark);

        // 审核通过时确保积分已计入（打卡时已自动通过并计分，这里做校验）
        if (status == 1 && (record.getScoreEarned() == null || record.getScoreEarned() == 0)) {
            Task task = taskService.getById(record.getTaskId());
            int baseScore = (task != null && task.getWeight() != null) ? task.getWeight() : 10;
            User user = userService.getById(record.getUserId());
            int streak = (user != null) ? user.getContinuousDays() : 0;
            double bonus = calculateBonusRate(streak);
            record.setScoreEarned((int) Math.round(baseScore * (1 + bonus)));

            // 补发积分到用户
            if (user != null) {
                user.setTotalScore(user.getTotalScore() + record.getScoreEarned());
                userService.updateById(user);
            }
        }

        updateById(record);
        return record;
    }

    // ======================== 统计聚合（新增）========================

    /**
     * 获取打卡统计数据
     * @param range week | month | year
     * @return 包含汇总数据、趋势、分布的统计对象
     */
    public Map<String, Object> getPunchStats(Long userId, String range) {
        LocalDate today = LocalDate.now();
        LocalDate startDate;
        String rangeLabel;

        switch (range != null ? range : "week") {
            case "month":
                startDate = today.withDayOfMonth(1);
                rangeLabel = "本月";
                break;
            case "year":
                startDate = today.withDayOfYear(1);
                rangeLabel = "本年";
                break;
            case "week":
            default:
                startDate = today.minusDays(today.getDayOfWeek().getValue() - 1); // 本周一
                rangeLabel = "本周";
                break;
        }

        String startStr = startDate.format(DATE_FMT);
        String endStr = today.format(DATE_FMT);

        // 1. 基础汇总
        List<PunchRecord> records = getRecords(userId, startStr, endStr);

        long totalDays = records.stream()
                .map(r -> r.getPunchDate())
                .distinct()
                .count();

        long totalCount = records.size();
        int totalScore = records.stream()
                .mapToInt(r -> r.getScoreEarned() != null ? r.getScoreEarned() : 0)
                .sum();

        // 2. 完成率 = 实际打卡天数 / 应打卡天数
        long shouldDays = ChronoUnit.DAYS.between(startDate, today) + 1;
        double avgRate = shouldDays > 0
                ? BigDecimal.valueOf(totalDays)
                        .divide(BigDecimal.valueOf(shouldDays), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .doubleValue()
                : 0.0;

        // 3. 趋势数据（按天聚合完成/未完成）
        List<Map<String, Object>> trendData = buildTrendData(userId, startDate, today);

        // 4. 任务类型分布
        List<Map<String, Object>> typeDistribution = buildTypeDistribution(records);

        Map<String, Object> result = new HashMap<>();
        result.put("totalDays", totalDays);
        result.put("totalCount", totalCount);
        result.put("totalScore", totalScore);
        result.put("avgRate", (int) Math.round(avgRate));
        result.put("trendData", trendData);
        result.put("typeDistribution", typeDistribution);
        result.put("rangeLabel", rangeLabel);
        result.put("startDate", startStr);
        result.put("endDate", endStr);

        return result;
    }

    /**
     * 构建趋势数据：每天完成任务数 vs 未完成数
     * 未完成数只统计当天结束前已创建的任务，当天新添加的任务不影响之前日期
     */
    private List<Map<String, Object>> buildTrendData(Long userId, LocalDate from, LocalDate to) {
        List<Map<String, Object>> trend = new ArrayList<>();
        String[] dayNames = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};

        // 获取所有任务（用来算未完成，按创建时间过滤）
        List<Task> allTasks = taskService.getTaskList(userId);

        LocalDate checkDay = from;
        while (!checkDay.isAfter(to)) {
            String dayStr = checkDay.format(DATE_FMT);
            int dow = checkDay.getDayOfWeek().getValue(); // 1=Mon ... 7=Sun

            // 当天已完成打卡数
            long completed = lambdaQuery()
                    .eq(PunchRecord::getUserId, userId)
                    .eq(PunchRecord::getPunchDate, dayStr)
                    .count();

            // 当天应完成的任务数：只统计在当天结束前已创建的任务
            LocalDateTime dayEnd = checkDay.atTime(23, 59, 59);
            long existedTasks = allTasks.stream()
                    .filter(t -> t.getCreatedAt() != null && !t.getCreatedAt().isAfter(dayEnd))
                    .count();
            int pending = Math.max(0, (int) existedTasks - (int) completed);

            Map<String, Object> dayData = new HashMap<>();
            dayData.put("day", dayNames[dow - 1]);
            dayData.put("date", dayStr);
            dayData.put("completed", completed);
            dayData.put("pending", pending);
            trend.add(dayData);

            checkDay = checkDay.plusDays(1);
        }

        return trend;
    }

    /**
     * 构建任务类型分布
     */
    private List<Map<String, Object>> buildTypeDistribution(List<PunchRecord> records) {
        // 类型ID → 类型名映射
        Map<Integer, String> typeNameMap = new HashMap<>();
        typeNameMap.put(1, "学习");
        typeNameMap.put(2, "生活");
        typeNameMap.put(3, "自律");
        typeNameMap.put(5, "运动");

        // 颜色映射
        Map<Integer, String> colorMap = new HashMap<>();
        colorMap.put(1, "#409EFF"); // 学习-蓝
        colorMap.put(2, "#00C9A7"); // 生活-绿
        colorMap.put(3, "#9966FF"); // 自律-紫
        colorMap.put(5, "#FFA500"); // 运动-橙

        // 按 taskId 分组，再查类型
        Map<Integer, Integer> typeCount = new TreeMap<>();

        for (PunchRecord r : records) {
            Task t = taskService.getById(r.getTaskId());
            int typeId = (t != null && t.getTaskTypeId() != null) ? t.getTaskTypeId() : 1;
            typeCount.merge(typeId, 1, Integer::sum);
        }

        int grandTotal = typeCount.values().stream().mapToInt(Integer::intValue).sum();
        List<Map<String, Object>> distribution = new ArrayList<>();

        for (Map.Entry<Integer, Integer> entry : typeCount.entrySet()) {
            int typeId = entry.getKey();
            int count = entry.getValue();
            int percent = grandTotal > 0 ? (int) Math.round(count * 100.0 / grandTotal) : 0;

            Map<String, Object> item = new HashMap<>();
            item.put("name", typeNameMap.getOrDefault(typeId, "其他"));
            item.put("value", percent);
            item.put("color", colorMap.getOrDefault(typeId, "#999"));
            item.put("count", count);
            distribution.add(item);
        }

        return distribution;
    }
}
