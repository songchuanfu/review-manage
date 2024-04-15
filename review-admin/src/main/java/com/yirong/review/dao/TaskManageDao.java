package com.yirong.review.dao;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.mapper.BaseMapper;
import com.yirong.csp.common.vo.user.UserVo;
import com.yirong.review.entity.StatisField;
import com.yirong.review.entity.TaskManage;
import com.yirong.review.entity.vo.ReviewOrgVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface TaskManageDao extends BaseMapper<TaskManage> {

    List<TaskManage> findTaskManageList(Page<TaskManage> page, @Param("r") Map<String, Object> params);

    List<TaskManage> findTaskExecuteBackList(Page<TaskManage> page, @Param("r") Map<String, Object> params);

    List<StatisField> getTotalGroupByUnitId(Page<StatisField> page, @Param("r") Map<String, Object> params);

    List<StatisField> getTotalGroupByUserId(Page<StatisField> page, @Param("r") Map<String, Object> params);

    List<StatisField> getRwqkGroupByExecuteStatus();

    //根据最新创建时间获取最新的一条数据
    @Select("select * from rm_task_manage where del_flag='0' order by create_time desc limit 1")
    TaskManage findNewTask();

    void createExcuteBackTable(@Param("fileTableName") String fileTableName,@Param("backTableName") String backTableName);

    List<UserVo> selectByOrgId(@Param("orgId") String orgId,@Param("roleCodeList") Object[] roleCodeList);
    List<ReviewOrgVo> selectCountGroupByRole(@Param("orgId") String orgId, @Param("roleCodeList") Object[] roleCodeList);
//    @Select("select * from mw_catalog where parent_catalog_code=#{pid} and status = 1 ORDER BY order_num")
//    List<TaskManage> findListByPid(@Param("pid") String pid);
//
//    @Select("select * from mw_catalog where catalog_code=#{code}" )
//    TaskManage findCatalogNameByCode(String code);

}
