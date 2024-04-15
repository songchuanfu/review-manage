package com.yirong.review.dao;

import com.yirong.csp.common.mapper.BaseMapper;
import com.yirong.review.entity.TaskBackFile;
import com.yirong.review.entity.TaskFile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TaskBackFileDao extends BaseMapper<TaskBackFile> {
    TaskBackFile findById(@Param("excuteBackTable") String excuteBackTable,@Param("id") String id);
    int insertData(@Param("f") TaskBackFile taskBackFile);
    int updateDataById(@Param("f") TaskBackFile taskBackFile);
    int deleteDataById(@Param("excuteBackTable") String excuteBackTable,@Param("id") String id);
}
