package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oa.common.BusinessException;
import com.oa.entity.AttendanceRecord;
import com.oa.entity.LeaveRequest;
import com.oa.entity.SysConfig;
import com.oa.mapper.AttendanceRecordMapper;
import com.oa.mapper.LeaveRequestMapper;
import com.oa.mapper.SysConfigMapper;
import com.oa.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 考勤服务实现：上下班打卡、迟到早退判断、个人考勤查询
 */
@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    /** 考勤状态 */
    private static final int STATUS_NORMAL = 1;
    private static final int STATUS_LATE = 2;
    private static final int STATUS_EARLY = 3;
    private static final int STATUS_MISSING = 4;

    private final AttendanceRecordMapper attendanceRecordMapper;
    private final LeaveRequestMapper leaveRequestMapper;
    private final SysConfigMapper sysConfigMapper;

    /**
     * 上班打卡：判断是否迟到（打卡时间 > 上班时间 + 宽限分钟数）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AttendanceRecord checkIn(Long userId) {
        LocalDate today = LocalDate.now();
        AttendanceRecord existing = findByUserAndDate(userId, today);
        if (existing != null && existing.getCheckInTime() != null) {
            throw new BusinessException("今日已上班打卡，请勿重复操作");
        }

        LocalTime workStart = getWorkStart();
        int lateMinutes = getLateMinutes();
        LocalDateTime now = LocalDateTime.now();

        int status = STATUS_NORMAL;
        String remark = null;
        if (now.toLocalTime().isAfter(workStart.plusMinutes(lateMinutes))) {
            status = STATUS_LATE;
            remark = "迟到打卡";
        }

        AttendanceRecord record = existing != null ? existing : new AttendanceRecord();
        record.setUserId(userId);
        record.setWorkDate(today);
        record.setCheckInTime(now);
        record.setStatus(status);
        record.setRemark(remark);
        if (record.getId() == null) {
            attendanceRecordMapper.insert(record);
        } else {
            attendanceRecordMapper.updateById(record);
        }
        return record;
    }

    /**
     * 下班打卡：判断是否早退；若上班未打卡则记为缺卡
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AttendanceRecord checkOut(Long userId) {
        LocalDate today = LocalDate.now();
        AttendanceRecord record = findByUserAndDate(userId, today);
        LocalDateTime now = LocalDateTime.now();

        if (record == null) {
            // 上班未打卡，补下班卡记为缺卡
            record = new AttendanceRecord();
            record.setUserId(userId);
            record.setWorkDate(today);
            record.setCheckOutTime(now);
            record.setStatus(STATUS_MISSING);
            record.setRemark("上班未打卡");
            attendanceRecordMapper.insert(record);
            return record;
        }

        if (record.getCheckOutTime() != null) {
            throw new BusinessException("今日已下班打卡，请勿重复操作");
        }

        record.setCheckOutTime(now);
        // 早退：下班时间早于规定下班时间
        if (now.toLocalTime().isBefore(getWorkEnd())) {
            // 迟到优先，不覆盖迟到状态
            if (record.getStatus() == null || record.getStatus() == STATUS_NORMAL) {
                record.setStatus(STATUS_EARLY);
                record.setRemark("早退打卡");
            }
        } else if (record.getStatus() == null) {
            record.setStatus(STATUS_NORMAL);
        }
        attendanceRecordMapper.updateById(record);
        return record;
    }

    /**
     * 今日打卡状态：记录 + 系统考勤时间配置
     */
    @Override
    public Map<String, Object> getToday(Long userId) {
        Map<String, Object> data = new HashMap<>();
        data.put("record", findByUserAndDate(userId, LocalDate.now()));
        data.put("workStart", getWorkStart().format(DateTimeFormatter.ofPattern("HH:mm")));
        data.put("workEnd", getWorkEnd().format(DateTimeFormatter.ofPattern("HH:mm")));
        return data;
    }

    /**
     * 个人某月考勤记录（按日期倒序）
     */
    @Override
    public List<AttendanceRecord> getMonthRecords(Long userId, String month) {
        YearMonth ym = YearMonth.parse(month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        return attendanceRecordMapper.selectList(
                new LambdaQueryWrapper<AttendanceRecord>()
                        .eq(AttendanceRecord::getUserId, userId)
                        .between(AttendanceRecord::getWorkDate, start, end)
                        .orderByDesc(AttendanceRecord::getWorkDate));
    }

    /**
     * 个人某月已通过的请假记录
     */
    @Override
    public List<LeaveRequest> getMonthLeaves(Long userId, LocalDate start, LocalDate end) {
        return leaveRequestMapper.selectList(
                new LambdaQueryWrapper<LeaveRequest>()
                        .eq(LeaveRequest::getUserId, userId)
                        .eq(LeaveRequest::getStatus, 1)
                        .le(LeaveRequest::getStartTime, end.atTime(LocalTime.MAX))
                        .ge(LeaveRequest::getEndTime, start.atStartOfDay())
                        .orderByDesc(LeaveRequest::getCreateTime));
    }

    private AttendanceRecord findByUserAndDate(Long userId, LocalDate date) {
        return attendanceRecordMapper.selectOne(
                new LambdaQueryWrapper<AttendanceRecord>()
                        .eq(AttendanceRecord::getUserId, userId)
                        .eq(AttendanceRecord::getWorkDate, date));
    }

    /** 读取配置：上班时间（默认 09:00） */
    private LocalTime getWorkStart() {
        SysConfig config = getConfig("attendance.work_start");
        return config == null ? LocalTime.of(9, 0) : LocalTime.parse(config.getConfigValue());
    }

    /** 读取配置：下班时间（默认 18:00） */
    private LocalTime getWorkEnd() {
        SysConfig config = getConfig("attendance.work_end");
        return config == null ? LocalTime.of(18, 0) : LocalTime.parse(config.getConfigValue());
    }

    /** 读取配置：迟到宽限分钟数（默认 5 分钟） */
    private int getLateMinutes() {
        SysConfig config = getConfig("attendance.late_minutes");
        return config == null ? 5 : Integer.parseInt(config.getConfigValue());
    }

    private SysConfig getConfig(String key) {
        return sysConfigMapper.selectOne(
                new LambdaQueryWrapper<SysConfig>()
                        .eq(SysConfig::getConfigKey, key));
    }
}
