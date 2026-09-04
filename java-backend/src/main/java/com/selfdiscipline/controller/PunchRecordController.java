package com.selfdiscipline.controller;

import com.selfdiscipline.common.Result;
import com.selfdiscipline.entity.PunchRecord;
import com.selfdiscipline.entity.User;
import com.selfdiscipline.service.PunchRecordService;
import com.selfdiscipline.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/punch")
public class PunchRecordController {

    @Autowired
    private PunchRecordService punchRecordService;

    @Autowired
    private UserService userService;

    private Long resolveUserId() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof Long) {
                return (Long) auth.getPrincipal();
            }
        } catch (Exception ignored) {}
        return 0L;
    }

    /**
     * 打卡（核心入口）
     * 前端传 { taskId: number } 即可，其他字段后端自动填充
     */
    @PostMapping("/record")
    public Result punch(@RequestBody PunchRecord record) {
        Long userId = resolveUserId();
        if (userId == 0L) {
            return Result.error("用户未登录");
        }
        try {
            PunchRecord created = punchRecordService.punch(userId, record.getTaskId(), record);
            // 返回含积分和加成信息
            Map<String, Object> data = new java.util.HashMap<>();
            data.put("record", created);
            // 加成提示
            User user = userService.getById(userId);
            int streak = (user != null) ? user.getContinuousDays() : 0;
            String bonusDesc = streak >= 30 ? "连续30天加成 +20% 🔥" : streak >= 7 ? "连续7天加成 +10% ⚡" : "暂无加成";
            data.put("bonusInfo", bonusDesc);
            return Result.success("打卡成功！+" + created.getScoreEarned() + "分", data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /** 打卡记录列表（支持日期筛选 + 分页） */
    @GetMapping("/records")
    public Result getRecords(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = resolveUserId();
        List<PunchRecord> allRecords = punchRecordService.getRecords(userId, startDate, endDate);

        // 手动分页
        int total = allRecords.size();
        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);
        List<PunchRecord> pageData = fromIndex < total ? allRecords.subList(fromIndex, toIndex) : List.of();

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("records", pageData);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);

        return Result.success(result);
    }

    /** 今日打卡记录 */
    @GetMapping("/today")
    public Result getTodayRecords() {
        Long userId = resolveUserId();
        List<PunchRecord> records = punchRecordService.getTodayRecords(userId);
        return Result.success(records);
    }

    /**
     * 打卡统计聚合数据（首页/统计页共用）
     * range: week | month | year
     */
    @GetMapping("/stats")
    public Result getPunchStats(@RequestParam(defaultValue = "week") String range) {
        Long userId = resolveUserId();
        Map<String, Object> stats = punchRecordService.getPunchStats(userId, range);
        return Result.success(stats);
    }

    /** 审核（辅导员用） */
    @PostMapping("/review/{id}")
    public Result reviewRecord(@PathVariable Long id,
                             @RequestParam Integer status,
                             @RequestParam(required = false) String remark) {
        Long reviewerId = resolveUserId();
        PunchRecord record = punchRecordService.review(id, reviewerId, status, remark);
        return Result.success("审核成功", record);
    }
}
