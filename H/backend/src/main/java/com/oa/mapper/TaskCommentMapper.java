package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.TaskComment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 任务评论 Mapper
 */
@Mapper
public interface TaskCommentMapper extends BaseMapper<TaskComment> {
}
