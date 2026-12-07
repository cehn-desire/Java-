package com.oa.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 任务进度反馈实体（对应 task_progress_log 表）
 */
@Data
@TableName("task_progress_log")
public class TaskProgressLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 任务ID */
    private Long taskId;

    /** 反馈人ID */
    private Long userId;

    /** 本次反馈进度（0-100） */
    private Integer progress;

    /** 进度说明 */
    private String content;

    private LocalDateTime createTime;

    /** 反馈人姓名（联查字段） */
    @TableField(exist = false)
    private String userName;
}
