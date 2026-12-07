package com.oa.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 任务实体（对应 task 表）
 */
@Data
@TableName("task")
public class Task {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 任务标题 */
    private String title;

    /** 任务描述 */
    private String description;

    /** 创建人ID（分派人） */
    private Long creatorId;

    /** 负责人ID（执行人） */
    private Long assigneeId;

    /** 优先级：1低 2中 3高 */
    private Integer priority;

    /** 状态：0待开始 1进行中 2已完成 3已逾期 */
    private Integer status;

    /** 完成进度（0-100） */
    private Integer progress;

    /** 开始日期 */
    private LocalDate startDate;

    /** 截止日期 */
    private LocalDate deadline;

    /** 完成时间 */
    private LocalDateTime finishTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    /** 创建人姓名（联查字段） */
    @TableField(exist = false)
    private String creatorName;

    /** 负责人姓名（联查字段） */
    @TableField(exist = false)
    private String assigneeName;
}
