package com.oa.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 任务评论实体（对应 task_comment 表）
 */
@Data
@TableName("task_comment")
public class TaskComment {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 任务ID */
    private Long taskId;

    /** 评论人ID */
    private Long userId;

    /** 评论内容 */
    private String content;

    private LocalDateTime createTime;

    /** 评论人姓名（联查字段） */
    @TableField(exist = false)
    private String userName;
}
