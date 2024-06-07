package com.yirong.review.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.mapper.BaseMapper;
import com.yirong.review.entity.MakeBack;
import com.yirong.review.entity.MakeManage;
import com.yirong.review.entity.StatisField;
import com.yirong.review.entity.TaskBack;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface MakeBackDao extends BaseMapper<MakeBack> {

    List<MakeManage> findMakeBackList(Page<MakeManage> page, @Param("r") Map<String, Object> params);
    List<MakeManage> findMakeBackListNojudge(Page<MakeManage> page, @Param("r") Map<String, Object> params);
    List<MakeBack> getBackCountByMakeId(@Param("makeId") String makeId);

    List<MakeBack> getCountGroupByUnitId(Page<MakeBack> page, @Param("r") Map<String, Object> params);

    //查询反馈表数据量
    @Select("select count(id) from rm_make_execute_back")
    Integer getExecuteBackCount();

    @Select("select * from rm_make_execute_back where make_id=#{makeid} and user_id=#{userid}")
    MakeBack selectByMakeAndUserId(@Param("makeid") String makeid, @Param("userid") String userid);

    List<MakeBack> selectByMakeId(Page<MakeBack> page,@Param("r") Map<String, Object> params);

    @Delete("delete from rm_make_execute_back where make_id = #{makeId}")
    int deleteDataByMakeId(@Param("makeId") String makeId);

    List<StatisField> getMakeGroupByUnitId(@Param("r") Map<String, Object> params);
    List<StatisField> getMakeGroupByUserId(@Param("r") Map<String, Object> params);
}
