package com.oa.service;

import com.oa.entity.Task;
import com.oa.entity.TaskComment;
import com.oa.entity.TaskProgressLog;

import java.util.List;
import java.util.Map;

/**
 * 任务服务接口
 */
public interface TaskService {

    /**
     * 我的任务列表（我负责的 + 我创建的）
     *
     * @param status 状态筛选：0待开始 1进行中 2已完成 3已逾期，null 为全部
     */
    List<Task> getMyTasks(Long userId, Integer status);

    /**
     * 创建任务
     */
    Task createTask(Long creatorId, Task task);

    /**
     * 任务详情（含评论与进度日志）
     */
    Map<String, Object> getDetail(Long taskId);

    /**
     * 更新任务（创建人或负责人）
     */
    Task updateTask(Long userId, Task task);

    /**
     * 删除任务（仅创建人）
     */
    void deleteTask(Long userId, Long taskId);

    /**
     * 发表评论
     */
    TaskComment addComment(Long userId, Long taskId, String content);

    /**
     * 更新进度（仅负责人，写入进度日志并联动任务状态）
     */
    TaskProgressLog updateProgress(Long userId, Long taskId, Integer progress, String content);
}
