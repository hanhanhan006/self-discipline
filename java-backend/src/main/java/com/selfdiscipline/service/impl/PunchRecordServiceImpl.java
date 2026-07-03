package com.selfdiscipline.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.selfdiscipline.entity.PunchRecord;
import com.selfdiscipline.entity.User;
import com.selfdiscipline.entity.UserTask;
import com.selfdiscipline.mapper.PunchRecordMapper;
import com.selfdiscipline.service.PunchRecordService;
import com.selfdiscipline.service.UserService;
import com.selfdiscipline.service.UserTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PunchRecordServiceImpl extends ServiceImpl<PunchRecordMapper, PunchRecord> implements PunchRecordService {

    @Autowired
    private UserTaskService userTaskService;

    @Autowired
    private UserService userService;

    @Override
    @Transactional
    public PunchRecord punch(Long userId, Long taskId, PunchRecord record) {
        // 检查用户是否订阅了该任务
        UserTask userTask = userTaskService.getUserTask(userId, taskId);
        if (userTask == null || userTask.getStatus() != 1) {
            throw new RuntimeException("用户未订阅该任务");
        }
        
        // 检查今天是否已经打卡
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Long count = lambdaQuery()
                .eq(PunchRecord::getUserId, userId)
                .eq(PunchRecord::getTaskId, taskId)
                .eq(PunchRecord::getPunchDate, today)
                .count();
        
        if (count > 0) {
            throw new RuntimeException("今天已经打卡过了");
        }
        
        // 创建打卡记录
        record.setUserId(userId);
        record.setTaskId(taskId);
        record.setUserTaskId(userTask.getId());
        record.setPunchDate(today);
        record.setPunchTime(LocalDateTime.now());
        record.setPunchType(0); // 正常打卡
        record.setStatus(0); // 待审核
        record.setScoreEarned(0);
        
        save(record);
        
        // 更新用户连续打卡天数
        updateUserContinuousDays(userId);
        
        return record;
    }

    @Override
    public List<PunchRecord> getRecords(Long userId, String startDate, String endDate) {
        return lambdaQuery()
                .eq(PunchRecord::getUserId, userId)
                .ge(startDate != null, PunchRecord::getPunchDate, startDate)
                .le(endDate != null, PunchRecord::getPunchDate, endDate)
                .orderByDesc(PunchRecord::getPunchDate)
                .list();
    }

    @Override
    public PunchRecord review(Long recordId, Long reviewerId, Integer status, String remark) {
        PunchRecord record = getById(recordId);
        if (record == null) {
            throw new RuntimeException("打卡记录不存在");
        }
        
        record.setStatus(status);
        record.setReviewerId(reviewerId);
        record.setReviewRemark(remark);
        
        // 如果审核通过，计算积分
        if (status == 1) {
            // TODO: 计算积分逻辑
            record.setScoreEarned(10);
        }
        
        updateById(record);
        return record;
    }

    @Override
    public List<PunchRecord> getTodayRecords(Long userId) {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return lambdaQuery()
                .eq(PunchRecord::getUserId, userId)
                .eq(PunchRecord::getPunchDate, today)
                .list();
    }

    private void updateUserContinuousDays(Long userId) {
        User user = userService.getById(userId);
        if (user == null) {
            return;
        }
        
        // 简化逻辑：每天打卡连续天数+1
        user.setContinuousDays(user.getContinuousDays() + 1);
        
        // 更新历史最高连续天数
        if (user.getContinuousDays() > user.getMaxContinuousDays()) {
            user.setMaxContinuousDays(user.getContinuousDays());
        }
        
        userService.updateById(user);
    }
}