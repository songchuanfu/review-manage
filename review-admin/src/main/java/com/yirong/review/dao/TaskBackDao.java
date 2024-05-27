package com.yirong.review.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.mapper.BaseMapper;
import com.yirong.review.entity.StatisField;
import com.yirong.review.entity.TaskBack;
import com.yirong.review.entity.TaskBackFile;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface TaskBackDao extends BaseMapper<TaskBack> {
    //查询反馈表数据量
    @Select("select count(id) from ${backTableName}")
    Integer getExecuteBackCount(@Param("backTableName") String backTableName);

    @Select("select * from ${excuteBackTable} where task_id=#{taskid} and user_id=#{userid}")
    TaskBack selectByTaskAndUserId(@Param("excuteBackTable") String excuteBackTable, @Param("taskid") String taskid, @Param("userid") String userid);

    @Select("select * from ${excuteBackTable} where id=#{id}")
    TaskBack selectById(@Param("excuteBackTable") String excuteBackTable, @Param("id") String id);

    List<TaskBack> selectByTaskId(Page<TaskBack> page, @Param("r") Map<String, Object> params);

    @Select("select * from ${fileExcuteBackTable} where back_id=#{backid}")
    List<TaskBackFile> selectFileByBackId(@Param("fileExcuteBackTable") String fileExcuteBackTable, @Param("backid") String backid);

    List<TaskBack> getBackCountByTaskId(@Param("excuteBackTable") String excuteBackTable, @Param("taskId") String taskId);

    @Delete("delete from ${excuteBackTable} where task_id = #{taskId}")
    int deleteDataByTaskId(@Param("excuteBackTable") String excuteBackTable,@Param("taskId") String taskId);

    int selectCountByTaskId(@Param("excuteBackTable") String excuteBackTable,@Param("taskId") String taskId, @Param("backStatus") String backStatus);

    TaskBack findById(@Param("excuteBackTable") String excuteBackTable,@Param("id") String id);
    int insertData(@Param("f") TaskBack taskBack);
    int updateDataById(@Param("f") TaskBack taskBack);
    int deleteDataById(@Param("excuteBackTable") String excuteBackTable,@Param("id") String id);

    /**
     * 分页列表
     * @param page 分页对象
     * @param params 查询参数
     * @return  分页数据
     */
    List<TaskBack> findList(Page<TaskBack> page, @Param("f")  Map<String, Object> params);

    List<TaskBack> personList(Page<StatisField> page, @Param("r") Map<String, Object> todoParams);
    List<TaskBack> personListGroupUnitId(Page<StatisField> page, @Param("r") Map<String, Object> todoParams);
}
