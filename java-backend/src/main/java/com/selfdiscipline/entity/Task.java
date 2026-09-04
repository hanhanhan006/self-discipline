package com.selfdiscipline.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("task")
public class Task {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Integer taskTypeId;

    private String taskName;

    private String description;

    private Integer cycleType;

    private String cycleConfig;

    private String startTime;

    private String endTime;

    private Integer weight;

    private Integer isTemplate;

    private Long creatorId;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private Integer continuousDays;
}
