package com.oa.controller;

import com.oa.common.BusinessException;
import com.oa.common.Result;
import com.oa.entity.LeaveRequest;
import com.oa.security.UserContext;
import com.oa.service.LeaveService;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 请假接口：申请、我的列表、待审批、审批、撤销
 */
@RestController
@RequestMapping("/leave")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;

    /** 请假申请参数 */
    @Data
    public static class ApplyDTO {
        /** 请假类型：1事假 2病假 3年假 4调休 5其他 */
        private Integer leaveType;
        /** 开始时间，格式 yyyy-MM-dd HH:mm:ss */
        private LocalDateTime startTime;
        /** 结束时间，格式 yyyy-MM-dd HH:mm:ss */
        private LocalDateTime endTime;
        /** 请假原因 */
        @NotBlank(message = "请假原因不能为空")
        private String reason;
    }

    /** 审批参数 */
    @Data
    public static class ApproveDTO {
        /** 是否通过 */
        private Boolean pass;
        /** 审批意见 */
        private String comment;
    }

    /**
     * 提交请假申请
     */
    @PostMapping("/apply")
    public Result<LeaveRequest> apply(@Validated @RequestBody ApplyDTO dto) {
        LeaveRequest request = new LeaveRequest();
        request.setLeaveType(dto.getLeaveType() == null ? 1 : dto.getLeaveType());
        request.setStartTime(dto.getStartTime());
        request.setEndTime(dto.getEndTime());
        request.setReason(dto.getReason());
        return Result.success("请假申请已提交", leaveService.apply(UserContext.getUserId(), request));
    }

    /**
     * 我的请假列表
     */
    @GetMapping("/my")
    public Result<List<LeaveRequest>> my() {
        return Result.success(leaveService.getMyLeaves(UserContext.getUserId()));
    }

    /**
     * 待审批列表（主管/管理员）
     */
    @GetMapping("/pending")
    public Result<List<LeaveRequest>> pending() {
        checkManager();
        return Result.success(leaveService.getPending());
    }

    /**
     * 审批请假单（主管/管理员）
     */
    @PostMapping("/approve/{id}")
    public Result<LeaveRequest> approve(@PathVariable Long id, @RequestBody ApproveDTO dto) {
        checkManager();
        boolean pass = dto.getPass() != null && dto.getPass();
        return Result.success(pass ? "已通过" : "已驳回",
                leaveService.approve(UserContext.getUserId(), id, pass, dto.getComment()));
    }

    /**
     * 撤销请假申请（本人、待审批状态）
     */
    @PostMapping("/cancel/{id}")
    public Result<LeaveRequest> cancel(@PathVariable Long id) {
        return Result.success("已撤销", leaveService.cancel(UserContext.getUserId(), id));
    }

    /** 校验主管/管理员角色 */
    private void checkManager() {
        String role = UserContext.get().roleCode();
        if (!"MANAGER".equals(role) && !"ADMIN".equals(role)) {
            throw new BusinessException("无权限操作，仅主管/管理员可审批");
        }
    }
}
