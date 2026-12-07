-- =============================================================
-- 轻量化企业协作办公平台 数据库初始化脚本
-- 数据库：MySQL 8.0   字符集：utf8mb4
-- 说明：本脚本包含 23 张业务表及初始数据（三级角色、示例账号）
-- 执行方式：mysql -uroot -p < init.sql
-- =============================================================

CREATE DATABASE IF NOT EXISTS `oa_platform` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `oa_platform`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- -------------------------------------------------------------
-- 1. 用户表 sys_user
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username`    VARCHAR(50)  NOT NULL COMMENT '登录用户名',
  `password`    VARCHAR(100) NOT NULL COMMENT '密码（BCrypt加密）',
  `real_name`   VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
  `avatar`      VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `gender`      TINYINT      DEFAULT 0 COMMENT '性别：0未知 1男 2女',
  `email`       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  `dept_id`     BIGINT       DEFAULT NULL COMMENT '所属部门ID（sys_dept.id）',
  `role_id`     BIGINT       DEFAULT NULL COMMENT '角色ID（sys_role.id）',
  `status`      TINYINT      DEFAULT 1 COMMENT '状态：0禁用 1正常',
  `entry_date`  DATE         DEFAULT NULL COMMENT '入职日期',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_dept` (`dept_id`),
  KEY `idx_role` (`role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- -------------------------------------------------------------
-- 2. 部门表 sys_dept
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '部门ID',
  `name`        VARCHAR(50) NOT NULL COMMENT '部门名称',
  `parent_id`   BIGINT      DEFAULT 0 COMMENT '上级部门ID（0为顶级）',
  `leader_id`   BIGINT      DEFAULT NULL COMMENT '部门主管用户ID（sys_user.id）',
  `sort`        INT         DEFAULT 0 COMMENT '排序号',
  `status`      TINYINT     DEFAULT 1 COMMENT '状态：0停用 1正常',
  `create_time` DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     TINYINT     DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
  PRIMARY KEY (`id`),
  KEY `idx_parent` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- -------------------------------------------------------------
-- 3. 角色表 sys_role
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_code`   VARCHAR(50) NOT NULL COMMENT '角色编码：EMPLOYEE普通员工 MANAGER部门主管 ADMIN系统管理员',
  `role_name`   VARCHAR(50) NOT NULL COMMENT '角色名称',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
  `status`      TINYINT     DEFAULT 1 COMMENT '状态：0停用 1正常',
  `create_time` DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- -------------------------------------------------------------
-- 4. 权限表 sys_permission
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `perm_code`   VARCHAR(100) NOT NULL COMMENT '权限编码',
  `perm_name`   VARCHAR(50)  NOT NULL COMMENT '权限名称',
  `type`        TINYINT      DEFAULT 1 COMMENT '类型：1菜单 2按钮/操作',
  `parent_id`   BIGINT       DEFAULT 0 COMMENT '父权限ID（0为顶级）',
  `sort`        INT          DEFAULT 0 COMMENT '排序号',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_perm_code` (`perm_code`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- -------------------------------------------------------------
-- 5. 角色-权限关联表 sys_role_permission
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission` (
  `id`            BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id`       BIGINT NOT NULL COMMENT '角色ID（sys_role.id）',
  `permission_id` BIGINT NOT NULL COMMENT '权限ID（sys_permission.id）',
  PRIMARY KEY (`id`),
  KEY `idx_role` (`role_id`),
  KEY `idx_perm` (`permission_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- -------------------------------------------------------------
-- 6. 考勤记录表 attendance_record
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `attendance_record`;
CREATE TABLE `attendance_record` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '考勤记录ID',
  `user_id`        BIGINT       NOT NULL COMMENT '员工ID（sys_user.id）',
  `work_date`      DATE         NOT NULL COMMENT '考勤日期',
  `check_in_time`  DATETIME     DEFAULT NULL COMMENT '上班打卡时间',
  `check_out_time` DATETIME     DEFAULT NULL COMMENT '下班打卡时间',
  `status`         TINYINT      DEFAULT 1 COMMENT '状态：1正常 2迟到 3早退 4缺卡 5异常',
  `remark`         VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `create_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_date` (`user_id`, `work_date`),
  KEY `idx_date` (`work_date`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='考勤记录表';

-- -------------------------------------------------------------
-- 7. 考勤异常记录表 attendance_abnormal
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `attendance_abnormal`;
CREATE TABLE `attendance_abnormal` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '异常记录ID',
  `attendance_id` BIGINT       NOT NULL COMMENT '考勤记录ID（attendance_record.id）',
  `user_id`       BIGINT       NOT NULL COMMENT '员工ID',
  `abnormal_type` TINYINT      NOT NULL COMMENT '异常类型：1迟到 2早退 3缺卡 4漏打卡',
  `reason`        VARCHAR(255) DEFAULT NULL COMMENT '异常原因（员工申诉填写）',
  `handle_status` TINYINT      DEFAULT 0 COMMENT '处理状态：0待处理 1已确认正常 2已确认异常 3已驳回申诉',
  `handler_id`    BIGINT       DEFAULT NULL COMMENT '处理人ID',
  `handle_time`   DATETIME     DEFAULT NULL COMMENT '处理时间',
  `create_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='考勤异常记录表';

-- -------------------------------------------------------------
-- 8. 请假申请表 leave_request
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `leave_request`;
CREATE TABLE `leave_request` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '请假单ID',
  `user_id`         BIGINT       NOT NULL COMMENT '申请人ID',
  `leave_type`      TINYINT      NOT NULL COMMENT '请假类型：1事假 2病假 3年假 4调休 5其他',
  `start_time`      DATETIME     NOT NULL COMMENT '开始时间',
  `end_time`        DATETIME     NOT NULL COMMENT '结束时间',
  `duration`        DECIMAL(5,1) NOT NULL COMMENT '请假时长（小时）',
  `reason`          VARCHAR(500) NOT NULL COMMENT '请假原因',
  `status`          TINYINT      DEFAULT 0 COMMENT '状态：0待审批 1已通过 2已驳回 3已撤销',
  `approver_id`     BIGINT       DEFAULT NULL COMMENT '审批人ID',
  `approve_time`    DATETIME     DEFAULT NULL COMMENT '审批时间',
  `approve_comment` VARCHAR(255) DEFAULT NULL COMMENT '审批意见',
  `create_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='请假申请表';

-- -------------------------------------------------------------
-- 9. 加班申请表 overtime_request
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `overtime_request`;
CREATE TABLE `overtime_request` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '加班单ID',
  `user_id`         BIGINT       NOT NULL COMMENT '申请人ID',
  `overtime_date`   DATE         NOT NULL COMMENT '加班日期',
  `start_time`      DATETIME     NOT NULL COMMENT '开始时间',
  `end_time`        DATETIME     NOT NULL COMMENT '结束时间',
  `hours`           DECIMAL(5,1) NOT NULL COMMENT '加班时长（小时）',
  `reason`          VARCHAR(500) NOT NULL COMMENT '加班原因',
  `status`          TINYINT      DEFAULT 0 COMMENT '状态：0待审批 1已通过 2已驳回 3已撤销',
  `approver_id`     BIGINT       DEFAULT NULL COMMENT '审批人ID',
  `approve_time`    DATETIME     DEFAULT NULL COMMENT '审批时间',
  `approve_comment` VARCHAR(255) DEFAULT NULL COMMENT '审批意见',
  `create_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='加班申请表';

-- -------------------------------------------------------------
-- 10. 任务表 task
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `task`;
CREATE TABLE `task` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `title`       VARCHAR(100) NOT NULL COMMENT '任务标题',
  `description` TEXT        COMMENT '任务描述',
  `creator_id`  BIGINT      NOT NULL COMMENT '创建人ID（分派人）',
  `assignee_id` BIGINT      DEFAULT NULL COMMENT '负责人ID（执行人）',
  `priority`    TINYINT     DEFAULT 2 COMMENT '优先级：1低 2中 3高',
  `status`      TINYINT     DEFAULT 0 COMMENT '状态：0待开始 1进行中 2已完成 3已逾期',
  `progress`    INT         DEFAULT 0 COMMENT '完成进度（0-100）',
  `start_date`  DATE        DEFAULT NULL COMMENT '开始日期',
  `deadline`    DATE        DEFAULT NULL COMMENT '截止日期',
  `finish_time` DATETIME    DEFAULT NULL COMMENT '完成时间',
  `create_time` DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_creator` (`creator_id`),
  KEY `idx_assignee` (`assignee_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='任务表';

-- -------------------------------------------------------------
-- 11. 任务评论表 task_comment
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `task_comment`;
CREATE TABLE `task_comment` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `task_id`     BIGINT       NOT NULL COMMENT '任务ID（task.id）',
  `user_id`     BIGINT       NOT NULL COMMENT '评论人ID',
  `content`     VARCHAR(500) NOT NULL COMMENT '评论内容',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  PRIMARY KEY (`id`),
  KEY `idx_task` (`task_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='任务评论表';

-- -------------------------------------------------------------
-- 12. 任务进度反馈表 task_progress_log
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `task_progress_log`;
CREATE TABLE `task_progress_log` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '反馈ID',
  `task_id`     BIGINT       NOT NULL COMMENT '任务ID（task.id）',
  `user_id`     BIGINT       NOT NULL COMMENT '反馈人ID',
  `progress`    INT          NOT NULL COMMENT '本次反馈进度（0-100）',
  `content`     VARCHAR(500) DEFAULT NULL COMMENT '进度说明',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '反馈时间',
  PRIMARY KEY (`id`),
  KEY `idx_task` (`task_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='任务进度反馈表';

-- -------------------------------------------------------------
-- 13. 审批流程模板表 approval_template
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `approval_template`;
CREATE TABLE `approval_template` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '模板ID',
  `name`           VARCHAR(100) NOT NULL COMMENT '模板名称（如：请假审批流程）',
  `biz_type`       VARCHAR(50)  NOT NULL COMMENT '业务类型：LEAVE请假 OVERTIME加班 GENERIC通用',
  `condition_rule` TEXT         COMMENT '条件路由规则（JSON，如请假>3天需管理员审批）',
  `status`         TINYINT      DEFAULT 1 COMMENT '状态：0停用 1启用',
  `description`    VARCHAR(255) DEFAULT NULL COMMENT '模板说明',
  `create_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_biz_type` (`biz_type`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='审批流程模板表';

-- -------------------------------------------------------------
-- 14. 审批节点表 approval_node
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `approval_node`;
CREATE TABLE `approval_node` (
  `id`            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '节点ID',
  `template_id`   BIGINT      NOT NULL COMMENT '模板ID（approval_template.id）',
  `node_order`    INT         NOT NULL COMMENT '节点顺序（1起，多级审批按顺序流转）',
  `node_name`     VARCHAR(50) NOT NULL COMMENT '节点名称（如：部门主管审批）',
  `approver_type` TINYINT     NOT NULL COMMENT '审批人类型：1指定人 2部门主管 3系统管理员',
  `approver_id`   BIGINT      DEFAULT NULL COMMENT '指定审批人ID（approver_type=1时有效）',
  `create_time`   DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_template` (`template_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='审批节点表';

-- -------------------------------------------------------------
-- 15. 审批申请表 approval_request
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `approval_request`;
CREATE TABLE `approval_request` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '审批实例ID',
  `template_id`  BIGINT       NOT NULL COMMENT '流程模板ID',
  `biz_id`       BIGINT       DEFAULT NULL COMMENT '关联业务单ID（如leave_request.id）',
  `user_id`      BIGINT       NOT NULL COMMENT '发起人ID',
  `title`        VARCHAR(100) NOT NULL COMMENT '审批标题',
  `content`      TEXT         COMMENT '审批内容（JSON存储表单数据）',
  `current_node` INT          DEFAULT 1 COMMENT '当前审批节点序号',
  `status`       TINYINT      DEFAULT 0 COMMENT '状态：0审批中 1已通过 2已驳回 3已撤销',
  `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '发起时间',
  `finish_time`  DATETIME     DEFAULT NULL COMMENT '结束时间（通过/驳回）',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_template` (`template_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='审批申请表';

-- -------------------------------------------------------------
-- 16. 审批记录表 approval_record
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `approval_record`;
CREATE TABLE `approval_record` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '审批记录ID',
  `request_id`  BIGINT       NOT NULL COMMENT '审批实例ID（approval_request.id）',
  `node_id`     BIGINT       NOT NULL COMMENT '审批节点ID（approval_node.id）',
  `approver_id` BIGINT       NOT NULL COMMENT '审批人ID',
  `action`      TINYINT      NOT NULL COMMENT '审批动作：1通过 2驳回',
  `comment`     VARCHAR(500) DEFAULT NULL COMMENT '审批意见',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '审批时间',
  PRIMARY KEY (`id`),
  KEY `idx_request` (`request_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='审批记录表';

-- -------------------------------------------------------------
-- 17. 公告表 notice
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `title`        VARCHAR(100) NOT NULL COMMENT '公告标题',
  `content`      TEXT         NOT NULL COMMENT '公告内容',
  `publisher_id` BIGINT       NOT NULL COMMENT '发布人ID',
  `status`       TINYINT      DEFAULT 0 COMMENT '状态：0草稿 1已发布 2已撤回',
  `publish_time` DATETIME     DEFAULT NULL COMMENT '发布时间',
  `revoke_time`  DATETIME     DEFAULT NULL COMMENT '撤回时间',
  `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- -------------------------------------------------------------
-- 18. 日报表 daily_report
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `daily_report`;
CREATE TABLE `daily_report` (
  `id`            BIGINT   NOT NULL AUTO_INCREMENT COMMENT '日报ID',
  `user_id`       BIGINT   NOT NULL COMMENT '提交人ID',
  `report_date`   DATE     NOT NULL COMMENT '日报日期',
  `today_work`    TEXT     COMMENT '今日工作内容',
  `tomorrow_plan` TEXT     COMMENT '明日工作计划',
  `problems`      TEXT     COMMENT '遇到的问题',
  `status`        TINYINT  DEFAULT 0 COMMENT '状态：0草稿 1已提交',
  `submit_time`   DATETIME DEFAULT NULL COMMENT '提交时间',
  `create_time`   DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`   DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_date` (`user_id`, `report_date`),
  KEY `idx_date` (`report_date`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='日报表';

-- -------------------------------------------------------------
-- 19. 周报表 weekly_report
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `weekly_report`;
CREATE TABLE `weekly_report` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '周报ID',
  `user_id`     BIGINT   NOT NULL COMMENT '提交人ID',
  `week_start`  DATE     NOT NULL COMMENT '本周开始日期（周一）',
  `week_end`    DATE     NOT NULL COMMENT '本周结束日期（周日）',
  `content`     TEXT     COMMENT '周报内容（本周总结/下周计划/问题建议）',
  `status`      TINYINT  DEFAULT 0 COMMENT '状态：0草稿 1已提交',
  `submit_time` DATETIME DEFAULT NULL COMMENT '提交时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_week` (`user_id`, `week_start`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='周报表';

-- -------------------------------------------------------------
-- 20. 日程表 schedule
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `schedule`;
CREATE TABLE `schedule` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日程ID',
  `user_id`     BIGINT       NOT NULL COMMENT '所属用户ID',
  `title`       VARCHAR(100) NOT NULL COMMENT '日程标题',
  `content`     VARCHAR(500) DEFAULT NULL COMMENT '日程内容',
  `start_time`  DATETIME     NOT NULL COMMENT '开始时间',
  `end_time`    DATETIME     NOT NULL COMMENT '结束时间',
  `status`      TINYINT      DEFAULT 0 COMMENT '状态：0未开始 1进行中 2已完成 3已取消',
  `archived`    TINYINT      DEFAULT 0 COMMENT '归档标记：0未归档 1已归档',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_start` (`start_time`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='日程表';

-- -------------------------------------------------------------
-- 21. 消息表 message
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `user_id`     BIGINT       NOT NULL COMMENT '接收人ID',
  `type`        TINYINT      NOT NULL COMMENT '消息类型：1公告提醒 2审批通知 3任务消息 4系统消息',
  `title`       VARCHAR(100) NOT NULL COMMENT '消息标题',
  `content`     VARCHAR(500) DEFAULT NULL COMMENT '消息内容',
  `biz_id`      BIGINT       DEFAULT NULL COMMENT '关联业务ID（如公告ID/审批单ID/任务ID）',
  `is_read`     TINYINT      DEFAULT 0 COMMENT '是否已读：0未读 1已读',
  `read_time`   DATETIME     DEFAULT NULL COMMENT '阅读时间',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（推送时间）',
  PRIMARY KEY (`id`),
  KEY `idx_user_read` (`user_id`, `is_read`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='消息表（WebSocket实时推送落地）';

-- -------------------------------------------------------------
-- 22. 操作日志表 operation_log
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id`     BIGINT       DEFAULT NULL COMMENT '操作人ID',
  `username`    VARCHAR(50)  DEFAULT NULL COMMENT '操作人用户名',
  `module`      VARCHAR(50)  DEFAULT NULL COMMENT '操作模块（如：考勤管理）',
  `operation`   VARCHAR(100) DEFAULT NULL COMMENT '操作内容（如：删除用户）',
  `method`      VARCHAR(200) DEFAULT NULL COMMENT '请求方法（类名.方法名）',
  `params`      TEXT         COMMENT '请求参数',
  `ip`          VARCHAR(50)  DEFAULT NULL COMMENT '操作IP地址',
  `status`      TINYINT      DEFAULT 1 COMMENT '执行状态：0失败 1成功',
  `error_msg`   VARCHAR(500) DEFAULT NULL COMMENT '异常信息',
  `cost_time`   BIGINT       DEFAULT NULL COMMENT '耗时（毫秒）',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_create` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- -------------------------------------------------------------
-- 23. 系统参数表 sys_config
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '参数ID',
  `config_key`    VARCHAR(100) NOT NULL COMMENT '参数键',
  `config_value`  VARCHAR(500) NOT NULL COMMENT '参数值',
  `description`   VARCHAR(255) DEFAULT NULL COMMENT '参数说明',
  `create_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='系统参数表';

-- -------------------------------------------------------------
-- 24. 数据备份记录表 backup_log
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `backup_log`;
CREATE TABLE `backup_log` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '备份ID',
  `backup_name` VARCHAR(200) NOT NULL COMMENT '备份文件名',
  `file_path`   VARCHAR(255) NOT NULL COMMENT '备份文件路径',
  `file_size`   BIGINT       DEFAULT NULL COMMENT '文件大小（字节）',
  `backup_type` TINYINT      DEFAULT 1 COMMENT '备份方式：1手动备份 2自动备份',
  `status`      TINYINT      DEFAULT 1 COMMENT '状态：0失败 1成功',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '备份时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='数据备份记录表';

-- =============================================================
-- 初始数据
-- =============================================================

-- 部门数据
INSERT INTO `sys_dept` (`id`, `name`, `parent_id`, `leader_id`, `sort`) VALUES
(1, '总部', 0, 3, 0),
(2, '研发部', 1, 3, 1),
(3, '人事部', 1, NULL, 2),
(4, '市场部', 1, NULL, 3);

-- 角色数据
INSERT INTO `sys_role` (`id`, `role_code`, `role_name`, `description`) VALUES
(1, 'EMPLOYEE', '普通员工', '完成个人日常办公事务，如打卡、任务执行、发起审批等'),
(2, 'MANAGER', '部门主管', '在员工功能基础上，负责本部门考勤、审批、任务分派等管理工作'),
(3, 'ADMIN', '系统管理员', '负责用户、公告、数据统计与系统参数等全局管理工作');

-- 权限数据（菜单级 + 操作级）
INSERT INTO `sys_permission` (`id`, `perm_code`, `perm_name`, `type`, `parent_id`, `sort`) VALUES
(1,  'dashboard',        '工作台',     1, 0, 1),
(2,  'attendance',       '考勤管理',   1, 0, 2),
(3,  'attendance:check', '打卡操作',   2, 2, 1),
(4,  'attendance:leave', '请假申请',   2, 2, 2),
(5,  'task',             '任务协作',   1, 0, 3),
(6,  'task:assign',      '任务分派',   2, 5, 1),
(7,  'task:audit',       '任务审核',   2, 5, 2),
(8,  'approval',         '审批中心',   1, 0, 4),
(9,  'approval:handle',  '审批处理',   2, 8, 1),
(10, 'approval:config',  '流程配置',   2, 8, 2),
(11, 'notice',           '公告管理',   1, 0, 5),
(12, 'notice:publish',   '公告发布',   2, 11, 1),
(13, 'contacts',         '通讯录',     1, 0, 6),
(14, 'report',           '日报周报',   1, 0, 7),
(15, 'schedule',         '日程管理',   1, 0, 8),
(16, 'statistics',       '数据统计',   1, 0, 9),
(17, 'system',           '系统管理',   1, 0, 10),
(18, 'system:user',      '用户管理',   2, 17, 1),
(19, 'system:backup',    '数据备份',   2, 17, 2),
(20, 'system:log',       '操作日志',   2, 17, 3);

-- 角色-权限关联
-- 普通员工：工作台、考勤(打卡/请假)、任务、审批、公告、通讯录、日报周报、日程
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,8),(1,11),(1,13),(1,14),(1,15);
-- 部门主管：员工权限 + 任务分派/审核 + 审批处理
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(2,1),(2,2),(2,3),(2,4),(2,5),(2,6),(2,7),(2,8),(2,9),(2,11),(2,13),(2,14),(2,15),(2,16);
-- 系统管理员：全部权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(3,1),(3,2),(3,3),(3,4),(3,5),(3,6),(3,7),(3,8),(3,9),(3,10),(3,11),(3,12),(3,13),(3,14),(3,15),(3,16),(3,17),(3,18),(3,19),(3,20);

-- 用户数据（初始密码均为 123456，BCrypt加密）
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `gender`, `email`, `phone`, `dept_id`, `role_id`, `status`, `entry_date`) VALUES
(1, 'admin',    '$2b$10$0x0yOLMY5M77FSoFATr5vukg6FSHlB/bwEAoPLFLR7m/Ccd28dGR.', '系统管理员', 1, 'admin@oa.com',    '13800000001', 1, 3, 1, '2023-09-01'),
(2, 'manager',  '$2b$10$0x0yOLMY5M77FSoFATr5vukg6FSHlB/bwEAoPLFLR7m/Ccd28dGR.', '张主管',     1, 'manager@oa.com',  '13800000002', 2, 2, 1, '2023-09-01'),
(3, 'employee', '$2b$10$0x0yOLMY5M77FSoFATr5vukg6FSHlB/bwEAoPLFLR7m/Ccd28dGR.', '李员工',     2, 'employee@oa.com','13800000003', 2, 1, 1, '2024-03-01');

-- 部门主管回填（研发部主管=张主管）
UPDATE `sys_dept` SET `leader_id` = 2 WHERE `id` = 2;

-- 审批流程模板与节点
INSERT INTO `approval_template` (`id`, `name`, `biz_type`, `condition_rule`, `status`, `description`) VALUES
(1, '请假审批流程', 'LEAVE',
 '{"rules":[{"condition":"duration<=8","node":[1]},{"condition":"duration>8","node":[1,2]}]}',
 1, '请假≤1天仅部门主管审批；超过1天追加系统管理员审批'),
(2, '加班审批流程', 'OVERTIME',
 '{"rules":[{"condition":"hours<=4","node":[1]},{"condition":"hours>4","node":[1,2]}]}',
 1, '加班≤4小时仅部门主管审批；超过4小时追加系统管理员审批'),
(3, '通用审批流程', 'GENERIC',
 '{"rules":[{"condition":"default","node":[1]}]}',
 1, '通用申请由部门主管审批');

INSERT INTO `approval_node` (`id`, `template_id`, `node_order`, `node_name`, `approver_type`) VALUES
(1, 1, 1, '部门主管审批', 2),
(2, 1, 2, '系统管理员审批', 3),
(3, 2, 1, '部门主管审批', 2),
(4, 2, 2, '系统管理员审批', 3),
(5, 3, 1, '部门主管审批', 2);

-- 系统参数（考勤相关）
INSERT INTO `sys_config` (`config_key`, `config_value`, `description`) VALUES
('attendance.work_start', '09:00', '上班时间'),
('attendance.work_end',   '18:00', '下班时间'),
('attendance.late_minutes', '5', '迟到宽限分钟数（超过记为迟到）'),
('attendance.allow_radius', '500', '打卡允许范围（米，预留定位打卡）'),
('report.daily_remind_time', '17:30', '日报提醒时间'),
('system.name', '轻量化企业协作办公平台', '系统名称');

-- 示例公告
INSERT INTO `notice` (`id`, `title`, `content`, `publisher_id`, `status`, `publish_time`) VALUES
(1, '欢迎使用轻量化企业协作办公平台', '各位同事：企业协作办公平台已上线，请及时登录并完善个人信息，按部门要求完成每日考勤打卡。', 1, 1, NOW());

SET FOREIGN_KEY_CHECKS = 1;
