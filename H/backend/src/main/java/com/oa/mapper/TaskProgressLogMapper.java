package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.TaskProgressLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 任务进度反馈 Mapper
 */
@Mapper
public interface TaskProgressLogMapper extends BaseMapper<TaskProgressLog> {
}
