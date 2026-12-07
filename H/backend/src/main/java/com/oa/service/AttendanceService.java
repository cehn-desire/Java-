package com.oa.service;

import com.oa.entity.AttendanceRecord;
import com.oa.entity.LeaveRequest;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 考勤服务接口
 */
public interface AttendanceService {

    /**
     * 上班打卡
     */
    AttendanceRecord checkIn(Long userId);

    /**
     * 下班打卡
     */
    AttendanceRecord checkOut(Long userId);

    /**
     * 查询今日打卡状态
     */
    Map<String, Object> getToday(Long userId);

    /**
     * 查询个人某月考勤记录
     *
     * @param userId 员工ID
     * @param month  月份，如 2026-11
     */
    List<AttendanceRecord> getMonthRecords(Long userId, String month);

    /**
     * 查询请假记录（仅供考勤页引用，实际请假逻辑在 LeaveService）
     */
    List<LeaveRequest> getMonthLeaves(Long userId, LocalDate start, LocalDate end);
}
