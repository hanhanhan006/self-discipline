package com.selfdiscipline.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("punch_record")
public class PunchRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userTaskId;

    private Long userId;

    private Long taskId;

    private String punchDate;

    private LocalDateTime punchTime;

    private Integer punchType;

    private String contentText;

    private String imageUrls;

    private String videoUrl;

    private String location;

    private BigDecimal locationLat;

    private BigDecimal locationLng;

    private BigDecimal aiValidScore;

    private String aiValidateResult;

    private Integer status;

    private Long reviewerId;

    private String reviewRemark;

    private Integer scoreEarned;

    @TableField(exist = false)
    private Integer taskTypeId;

    @TableField(exist = false)
    private String taskName;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableLogic
    private Integer deleted;
}