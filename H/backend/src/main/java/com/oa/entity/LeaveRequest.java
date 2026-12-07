package com.oa.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 请假申请实体（对应 leave_request 表）
 */
@Data
@TableName("leave_request")
public class LeaveRequest {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 申请人ID */
    private Long userId;

    /** 请假类型：1事假 2病假 3年假 4调休 5其他 */
    private Integer leaveType;

    /** 开始时间 */
    private LocalDateTime startTime;

    /** 结束时间 */
    private LocalDateTime endTime;

    /** 请假时长（小时） */
    private BigDecimal duration;

    /** 请假原因 */
    private String reason;

    /** 状态：0待审批 1已通过 2已驳回 3已撤销 */
    private Integer status;

    /** 审批人ID */
    private Long approverId;

    /** 审批时间 */
    private LocalDateTime approveTime;

    /** 审批意见 */
    private String approveComment;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    /** 申请人姓名（联查字段，非表字段） */
    @TableField(exist = false)
    private String applicantName;
}
