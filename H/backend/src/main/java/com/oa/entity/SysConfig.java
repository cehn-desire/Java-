package com.oa.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统参数实体（对应 sys_config 表）
 */
@Data
@TableName("sys_config")
public class SysConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 参数键，如 attendance.work_start */
    private String configKey;

    /** 参数值 */
    private String configValue;

    /** 参数说明 */
    private String description;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
