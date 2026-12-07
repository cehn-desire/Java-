package com.oa.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 考勤记录实体（对应 attendance_record 表）
 */
@Data
@TableName("attendance_record")
public class AttendanceRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 员工ID */
    private Long userId;

    /** 考勤日期 */
    private LocalDate workDate;

    /** 上班打卡时间 */
    private LocalDateTime checkInTime;

    /** 下班打卡时间 */
    private LocalDateTime checkOutTime;

    /** 状态：1正常 2迟到 3早退 4缺卡 5异常 */
    private Integer status;

    /** 备注 */
    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
