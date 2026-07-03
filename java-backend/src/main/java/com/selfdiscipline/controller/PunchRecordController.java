package com.selfdiscipline.controller;

import com.selfdiscipline.common.Result;
import com.selfdiscipline.entity.PunchRecord;
import com.selfdiscipline.service.PunchRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/punch")
public class PunchRecordController {

    @Autowired
    private PunchRecordService punchRecordService;

    @PostMapping("/record")
    public Result punch(@RequestBody PunchRecord record) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        
        try {
            PunchRecord createdRecord = punchRecordService.punch(userId, record.getTaskId(), record);
            return Result.success("打卡成功", createdRecord);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/records")
    public Result getRecords(@RequestParam(required = false) String startDate,
                           @RequestParam(required = false) String endDate) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        
        List<PunchRecord> records = punchRecordService.getRecords(userId, startDate, endDate);
        return Result.success(records);
    }

    @GetMapping("/today")
    public Result getTodayRecords() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        
        List<PunchRecord> records = punchRecordService.getTodayRecords(userId);
        return Result.success(records);
    }

    @PostMapping("/review/{id}")
    public Result reviewRecord(@PathVariable Long id,
                             @RequestParam Integer status,
                             @RequestParam(required = false) String remark) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long reviewerId = (Long) authentication.getPrincipal();
        
        PunchRecord record = punchRecordService.review(id, reviewerId, status, remark);
        return Result.success("审核成功", record);
    }
}