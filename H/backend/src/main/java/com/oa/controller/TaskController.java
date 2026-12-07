package com.oa.controller;

import com.oa.common.Result;
import com.oa.entity.Task;
import com.oa.entity.TaskComment;
import com.oa.entity.TaskProgressLog;
import com.oa.security.UserContext;
import com.oa.service.TaskService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 任务接口：列表、创建、详情、更新、删除、评论、进度反馈
 */
@RestController
@RequestMapping("/task")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    /** 创建任务参数 */
    @Data
    public static class CreateDTO {
        @NotBlank(message = "任务标题不能为空")
        private String title;
        private String description;
        @NotNull(message = "请选择任务负责人")
        private Long assigneeId;
        /** 优先级：1低 2中 3高 */
        private Integer priority;
        private LocalDate startDate;
        private LocalDate deadline;
    }

    /** 更新任务参数 */
    @Data
    public static class UpdateDTO {
        private String title;
        private String description;
        private Long assigneeId;
        private Integer priority;
        private LocalDate deadline;
        /** 状态：0待开始 1进行中 2已完成 3已逾期 */
        private Integer status;
        /** 进度（0-100） */
        private Integer progress;
    }

    /** 评论参数 */
    @Data
    public static class CommentDTO {
        @NotBlank(message = "评论内容不能为空")
        private String content;
    }

    /** 进度反馈参数 */
    @Data
    public static class ProgressDTO {
        @NotNull(message = "进度不能为空")
        private Integer progress;
        private String content;
    }

    /**
     * 我的任务列表
     *
     * @param status 状态筛选（可选）
     */
    @GetMapping("/my")
    public Result<List<Task>> my(@RequestParam(required = false) Integer status) {
        return Result.success(taskService.getMyTasks(UserContext.getUserId(), status));
    }

    /**
     * 创建任务
     */
    @PostMapping("/create")
    public Result<Task> create(@Validated @RequestBody CreateDTO dto) {
        Task task = new Task();
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setAssigneeId(dto.getAssigneeId());
        task.setPriority(dto.getPriority());
        task.setStartDate(dto.getStartDate());
        task.setDeadline(dto.getDeadline());
        return Result.success("任务创建成功", taskService.createTask(UserContext.getUserId(), task));
    }

    /**
     * 任务详情（含评论与进度日志）
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.success(taskService.getDetail(id));
    }

    /**
     * 更新任务
     */
    @PutMapping("/{id}")
    public Result<Task> update(@PathVariable Long id, @RequestBody UpdateDTO dto) {
        Task task = new Task();
        task.setId(id);
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setAssigneeId(dto.getAssigneeId());
        task.setPriority(dto.getPriority());
        task.setDeadline(dto.getDeadline());
        task.setStatus(dto.getStatus());
        task.setProgress(dto.getProgress());
        return Result.success("任务已更新", taskService.updateTask(UserContext.getUserId(), task));
    }

    /**
     * 删除任务（仅创建人）
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        taskService.deleteTask(UserContext.getUserId(), id);
        return Result.success("任务已删除", null);
    }

    /**
     * 发表评论
     */
    @PostMapping("/{id}/comment")
    public Result<TaskComment> comment(@PathVariable Long id, @Validated @RequestBody CommentDTO dto) {
        return Result.success("评论成功", taskService.addComment(UserContext.getUserId(), id, dto.getContent()));
    }

    /**
     * 更新进度（仅负责人）
     */
    @PostMapping("/{id}/progress")
    public Result<TaskProgressLog> progress(@PathVariable Long id, @Validated @RequestBody ProgressDTO dto) {
        return Result.success("进度已更新",
                taskService.updateProgress(UserContext.getUserId(), id, dto.getProgress(), dto.getContent()));
    }
}
