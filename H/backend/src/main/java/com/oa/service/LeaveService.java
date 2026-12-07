package com.oa.service;

import com.oa.entity.LeaveRequest;

import java.util.List;

/**
 * 请假服务接口
 */
public interface LeaveService {

    /**
     * 提交请假申请
     */
    LeaveRequest apply(Long userId, LeaveRequest request);

    /**
     * 我的请假列表（按创建时间倒序）
     */
    List<LeaveRequest> getMyLeaves(Long userId);

    /**
     * 待审批列表（主管/管理员）
     */
    List<LeaveRequest> getPending();

    /**
     * 审批请假单
     *
     * @param approverId 审批人ID
     * @param leaveId    请假单ID
     * @param pass       是否通过
     * @param comment    审批意见
     */
    LeaveRequest approve(Long approverId, Long leaveId, boolean pass, String comment);

    /**
     * 撤销请假申请（仅待审批状态可撤销）
     */
    LeaveRequest cancel(Long userId, Long leaveId);
}
