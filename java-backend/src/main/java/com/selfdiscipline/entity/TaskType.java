package com.selfdiscipline.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("task_type")
public class TaskType {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private String typeName;

    private String icon;

    private Integer defaultWeight;

    private Integer isSystem;
}