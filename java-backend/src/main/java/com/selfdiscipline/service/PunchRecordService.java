package com.selfdiscipline.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.selfdiscipline.entity.PunchRecord;
import java.util.List;

public interface PunchRecordService extends IService<PunchRecord> {
    PunchRecord punch(Long userId, Long taskId, PunchRecord record);
    List<PunchRecord> getRecords(Long userId, String startDate, String endDate);
    PunchRecord review(Long recordId, Long reviewerId, Integer status, String remark);
    List<PunchRecord> getTodayRecords(Long userId);
}