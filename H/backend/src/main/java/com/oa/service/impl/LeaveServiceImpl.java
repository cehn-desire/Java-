package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oa.common.BusinessException;
import com.oa.entity.LeaveRequest;
import com.oa.entity.User;
import com.oa.mapper.LeaveRequestMapper;
import com.oa.mapper.UserMapper;
import com.oa.service.LeaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 请假服务实现：申请、审批、撤销
 */
@Service
@RequiredArgsConstructor
public class LeaveServiceImpl implements LeaveService {

    /** 请假单状态 */
    private static final int STATUS_PENDING = 0;
    private static final int STATUS_APPROVED = 1;
    private static final int STATUS_REJECTED = 2;
    private static final int STATUS_CANCELED = 3;

    private final LeaveRequestMapper leaveRequestMapper;
    private final UserMapper userMapper;

    /**
     * 提交请假申请：校验时间并自动计算时长（小时，保留1位小数）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LeaveRequest apply(Long userId, LeaveRequest request) {
        if (request.getStartTime() == null || request.getEndTime() == null) {
            throw new BusinessException("请假开始/结束时间不能为空");
        }
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new BusinessException("结束时间必须晚于开始时间");
        }
        if (request.getReason() == null || request.getReason().trim().isEmpty()) {
            throw new BusinessException("请假原因不能为空");
        }
        long minutes = Duration.between(request.getStartTime(), request.getEndTime()).toMinutes();
        if (minutes < 30) {
            throw new BusinessException("请假时长不得少于半小时");
        }
        request.setId(null);
        request.setUserId(userId);
        request.setStatus(STATUS_PENDING);
        request.setDuration(BigDecimal.valueOf(minutes)
                .divide(BigDecimal.valueOf(60), 1, RoundingMode.HALF_UP));
        request.setCreateTime(LocalDateTime.now());
        leaveRequestMapper.insert(request);
        return request;
    }

    /**
     * 我的请假列表
     */
    @Override
    public List<LeaveRequest> getMyLeaves(Long userId) {
        return leaveRequestMapper.selectList(
                new LambdaQueryWrapper<LeaveRequest>()
                        .eq(LeaveRequest::getUserId, userId)
                        .orderByDesc(LeaveRequest::getCreateTime));
    }

    /**
     * 待审批列表（填充申请人姓名）
     */
    @Override
    public List<LeaveRequest> getPending() {
        List<LeaveRequest> list = leaveRequestMapper.selectList(
                new LambdaQueryWrapper<LeaveRequest>()
                        .eq(LeaveRequest::getStatus, STATUS_PENDING)
                        .orderByAsc(LeaveRequest::getCreateTime));
        // 批量查询申请人姓名
        List<Long> userIds = list.stream().map(LeaveRequest::getUserId).distinct().collect(Collectors.toList());
        if (!userIds.isEmpty()) {
            Map<Long, String> nameMap = userMapper.selectBatchIds(userIds).stream()
                    .collect(Collectors.toMap(User::getId, User::getRealName, (a, b) -> a));
            list.forEach(l -> l.setApplicantName(nameMap.get(l.getUserId())));
        }
        return list;
    }

    /**
     * 审批请假单：仅待审批状态可操作
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LeaveRequest approve(Long approverId, Long leaveId, boolean pass, String comment) {
        LeaveRequest leave = leaveRequestMapper.selectById(leaveId);
        if (leave == null) {
            throw new BusinessException("请假单不存在");
        }
        if (leave.getStatus() != STATUS_PENDING) {
            throw new BusinessException("该请假单已处理，请勿重复审批");
        }
        leave.setStatus(pass ? STATUS_APPROVED : STATUS_REJECTED);
        leave.setApproverId(approverId);
        leave.setApproveTime(LocalDateTime.now());
        leave.setApproveComment(comment);
        leaveRequestMapper.updateById(leave);
        return leave;
    }

    /**
     * 撤销请假申请：仅本人且待审批状态可撤销
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LeaveRequest cancel(Long userId, Long leaveId) {
        LeaveRequest leave = leaveRequestMapper.selectById(leaveId);
        if (leave == null) {
            throw new BusinessException("请假单不存在");
        }
        if (!leave.getUserId().equals(userId)) {
            throw new BusinessException("只能撤销本人的请假单");
        }
        if (leave.getStatus() != STATUS_PENDING) {
            throw new BusinessException("只有待审批的请假单可以撤销");
        }
        leave.setStatus(STATUS_CANCELED);
        leaveRequestMapper.updateById(leave);
        return leave;
    }
}
