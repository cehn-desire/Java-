package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oa.common.BusinessException;
import com.oa.entity.Task;
import com.oa.entity.TaskComment;
import com.oa.entity.TaskProgressLog;
import com.oa.entity.User;
import com.oa.mapper.TaskCommentMapper;
import com.oa.mapper.TaskMapper;
import com.oa.mapper.TaskProgressLogMapper;
import com.oa.mapper.UserMapper;
import com.oa.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 任务服务实现：创建、分配、进度反馈、评论、状态联动
 */
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    /** 任务状态 */
    private static final int STATUS_TODO = 0;
    private static final int STATUS_DOING = 1;
    private static final int STATUS_DONE = 2;
    private static final int STATUS_OVERDUE = 3;

    private final TaskMapper taskMapper;
    private final TaskCommentMapper taskCommentMapper;
    private final TaskProgressLogMapper taskProgressLogMapper;
    private final UserMapper userMapper;

    /**
     * 我的任务：我负责的 + 我创建的
     */
    @Override
    public List<Task> getMyTasks(Long userId, Integer status) {
        // 先刷新逾期状态
        refreshOverdue(userId);

        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<Task>()
                .and(w -> w.eq(Task::getAssigneeId, userId).or().eq(Task::getCreatorId, userId));
        if (status != null) {
            wrapper.eq(Task::getStatus, status);
        }
        wrapper.orderByAsc(Task::getStatus)
                .orderByDesc(Task::getPriority)
                .orderByAsc(Task::getDeadline);
        List<Task> list = taskMapper.selectList(wrapper);
        fillNames(list);
        return list;
    }

    /**
     * 创建任务
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Task createTask(Long creatorId, Task task) {
        if (task.getTitle() == null || task.getTitle().trim().isEmpty()) {
            throw new BusinessException("任务标题不能为空");
        }
        if (task.getAssigneeId() == null) {
            throw new BusinessException("请选择任务负责人");
        }
        task.setId(null);
        task.setCreatorId(creatorId);
        task.setStatus(task.getStatus() == null ? STATUS_TODO : task.getStatus());
        task.setProgress(task.getProgress() == null ? 0 : task.getProgress());
        if (task.getPriority() == null) {
            task.setPriority(2);
        }
        task.setCreateTime(LocalDateTime.now());
        taskMapper.insert(task);
        return task;
    }

    /**
     * 任务详情：任务 + 评论 + 进度日志
     */
    @Override
    public Map<String, Object> getDetail(Long taskId) {
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        List<Task> one = new ArrayList<>();
        one.add(task);
        fillNames(one);

        List<TaskComment> comments = taskCommentMapper.selectList(
                new LambdaQueryWrapper<TaskComment>()
                        .eq(TaskComment::getTaskId, taskId)
                        .orderByAsc(TaskComment::getCreateTime));
        fillCommentNames(comments);

        List<TaskProgressLog> logs = taskProgressLogMapper.selectList(
                new LambdaQueryWrapper<TaskProgressLog>()
                        .eq(TaskProgressLog::getTaskId, taskId)
                        .orderByDesc(TaskProgressLog::getCreateTime));
        fillLogNames(logs);

        Map<String, Object> data = new HashMap<>();
        data.put("task", task);
        data.put("comments", comments);
        data.put("progressLogs", logs);
        return data;
    }

    /**
     * 更新任务（创建人或负责人）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Task updateTask(Long userId, Task updated) {
        Task task = taskMapper.selectById(updated.getId());
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        boolean isCreator = task.getCreatorId().equals(userId);
        boolean isAssignee = task.getAssigneeId() != null && task.getAssigneeId().equals(userId);
        if (!isCreator && !isAssignee) {
            throw new BusinessException("仅创建人或负责人可修改任务");
        }
        // 负责人可改：进度、状态；创建人可改：标题、描述、负责人、优先级、截止日期
        if (updated.getProgress() != null) {
            task.setProgress(Math.max(0, Math.min(100, updated.getProgress())));
        }
        if (updated.getStatus() != null) {
            task.setStatus(updated.getStatus());
        }
        if (isCreator) {
            if (updated.getTitle() != null && !updated.getTitle().trim().isEmpty()) {
                task.setTitle(updated.getTitle());
            }
            if (updated.getDescription() != null) {
                task.setDescription(updated.getDescription());
            }
            if (updated.getAssigneeId() != null) {
                task.setAssigneeId(updated.getAssigneeId());
            }
            if (updated.getPriority() != null) {
                task.setPriority(updated.getPriority());
            }
            if (updated.getDeadline() != null) {
                task.setDeadline(updated.getDeadline());
            }
        }
        // 状态联动：完成时记录完成时间；完成态清零
        if (task.getStatus() == STATUS_DONE && task.getFinishTime() == null) {
            task.setFinishTime(LocalDateTime.now());
            task.setProgress(100);
        }
        if (task.getStatus() == STATUS_DOING && task.getProgress() == 100) {
            task.setStatus(STATUS_DONE);
            task.setFinishTime(LocalDateTime.now());
        }
        taskMapper.updateById(task);
        return task;
    }

    /**
     * 删除任务（仅创建人）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTask(Long userId, Long taskId) {
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if (!task.getCreatorId().equals(userId)) {
            throw new BusinessException("仅创建人可删除任务");
        }
        taskMapper.deleteById(taskId);
        taskCommentMapper.delete(new LambdaQueryWrapper<TaskComment>().eq(TaskComment::getTaskId, taskId));
        taskProgressLogMapper.delete(new LambdaQueryWrapper<TaskProgressLog>().eq(TaskProgressLog::getTaskId, taskId));
    }

    /**
     * 发表评论
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public TaskComment addComment(Long userId, Long taskId, String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new BusinessException("评论内容不能为空");
        }
        if (taskMapper.selectById(taskId) == null) {
            throw new BusinessException("任务不存在");
        }
        TaskComment comment = new TaskComment();
        comment.setTaskId(taskId);
        comment.setUserId(userId);
        comment.setContent(content.trim());
        comment.setCreateTime(LocalDateTime.now());
        taskCommentMapper.insert(comment);
        return comment;
    }

    /**
     * 更新进度（仅负责人）：写入进度日志并联动任务状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public TaskProgressLog updateProgress(Long userId, Long taskId, Integer progress, String content) {
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if (task.getAssigneeId() == null || !task.getAssigneeId().equals(userId)) {
            throw new BusinessException("仅负责人可反馈进度");
        }
        if (progress == null || progress < 0 || progress > 100) {
            throw new BusinessException("进度值必须在 0-100 之间");
        }
        // 写入进度日志
        TaskProgressLog log = new TaskProgressLog();
        log.setTaskId(taskId);
        log.setUserId(userId);
        log.setProgress(progress);
        log.setContent(content);
        log.setCreateTime(LocalDateTime.now());
        taskProgressLogMapper.insert(log);

        // 联动任务
        task.setProgress(progress);
        if (progress >= 100) {
            task.setStatus(STATUS_DONE);
            task.setFinishTime(LocalDateTime.now());
        } else if (progress > 0) {
            task.setStatus(STATUS_DOING);
        }
        taskMapper.updateById(task);
        return log;
    }

    /**
     * 逾期状态刷新：截止日期已过且未完成 → 已逾期
     */
    private void refreshOverdue(Long userId) {
        List<Task> tasks = taskMapper.selectList(
                new LambdaQueryWrapper<Task>()
                        .and(w -> w.eq(Task::getAssigneeId, userId).or().eq(Task::getCreatorId, userId))
                        .in(Task::getStatus, STATUS_TODO, STATUS_DOING)
                        .isNotNull(Task::getDeadline)
                        .lt(Task::getDeadline, LocalDate.now()));
        for (Task t : tasks) {
            t.setStatus(STATUS_OVERDUE);
            taskMapper.updateById(t);
        }
    }

    /** 批量填充创建人/负责人姓名 */
    private void fillNames(List<Task> list) {
        if (list.isEmpty()) {
            return;
        }
        List<Long> ids = list.stream()
                .flatMap(t -> {
                    List<Long> l = new ArrayList<>();
                    if (t.getCreatorId() != null) l.add(t.getCreatorId());
                    if (t.getAssigneeId() != null) l.add(t.getAssigneeId());
                    return l.stream();
                })
                .distinct().collect(Collectors.toList());
        Map<Long, String> nameMap = userMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(User::getId, User::getRealName, (a, b) -> a));
        list.forEach(t -> {
            t.setCreatorName(nameMap.get(t.getCreatorId()));
            t.setAssigneeName(nameMap.get(t.getAssigneeId()));
        });
    }

    /** 批量填充评论人姓名 */
    private void fillCommentNames(List<TaskComment> list) {
        if (list.isEmpty()) {
            return;
        }
        List<Long> ids = list.stream().map(TaskComment::getUserId).distinct().collect(Collectors.toList());
        Map<Long, String> nameMap = userMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(User::getId, User::getRealName, (a, b) -> a));
        list.forEach(c -> c.setUserName(nameMap.get(c.getUserId())));
    }

    /** 批量填充反馈人姓名 */
    private void fillLogNames(List<TaskProgressLog> list) {
        if (list.isEmpty()) {
            return;
        }
        List<Long> ids = list.stream().map(TaskProgressLog::getUserId).distinct().collect(Collectors.toList());
        Map<Long, String> nameMap = userMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(User::getId, User::getRealName, (a, b) -> a));
        list.forEach(l -> l.setUserName(nameMap.get(l.getUserId())));
    }
}
