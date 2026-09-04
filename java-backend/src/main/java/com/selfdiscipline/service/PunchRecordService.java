package com.selfdiscipline.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.selfdiscipline.entity.PunchRecord;
import java.util.List;
import java.util.Map;

public interface PunchRecordService extends IService<PunchRecord> {
    /** 打卡（含积分计算、连续天数更新） */
    PunchRecord punch(Long userId, Long taskId, PunchRecord record);

    /** 查询打卡记录（支持日期范围筛选） */
    List<PunchRecord> getRecords(Long userId, String startDate, String endDate);

    /** 审核 */
    PunchRecord review(Long recordId, Long reviewerId, Integer status, String remark);

    /** 今日打卡记录 */
    List<PunchRecord> getTodayRecords(Long userId);

    /** 打卡统计聚合数据 */
    Map<String, Object> getPunchStats(Long userId, String range);
}
