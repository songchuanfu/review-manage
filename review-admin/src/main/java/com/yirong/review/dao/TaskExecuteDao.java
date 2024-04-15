package com.yirong.review.dao;

import com.yirong.csp.common.mapper.BaseMapper;
import com.yirong.review.entity.TaskExecute;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TaskExecuteDao extends BaseMapper<TaskExecute> {
    List<TaskExecute> findTaskExecuteList(@Param("taskId") String taskId);
}
