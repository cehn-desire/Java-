package com.oa.controller;

import com.oa.common.Result;
import com.oa.entity.AttendanceRecord;
import com.oa.security.UserContext;
import com.oa.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 考勤接口：上下班打卡、今日状态、个人月考勤记录
 */
@RestController
@RequestMapping("/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    /**
     * 上班打卡
     */
    @PostMapping("/check-in")
    public Result<AttendanceRecord> checkIn() {
        return Result.success("上班打卡成功", attendanceService.checkIn(UserContext.getUserId()));
    }

    /**
     * 下班打卡
     */
    @PostMapping("/check-out")
    public Result<AttendanceRecord> checkOut() {
        return Result.success("下班打卡成功", attendanceService.checkOut(UserContext.getUserId()));
    }

    /**
     * 今日打卡状态（含系统考勤时间）
     */
    @GetMapping("/today")
    public Result<Map<String, Object>> today() {
        return Result.success(attendanceService.getToday(UserContext.getUserId()));
    }

    /**
     * 个人月考勤记录
     *
     * @param month 月份，格式 yyyy-MM，如 2026-11
     */
    @GetMapping("/my")
    public Result<List<AttendanceRecord>> my(@RequestParam String month) {
        return Result.success(attendanceService.getMonthRecords(UserContext.getUserId(), month));
    }
}
