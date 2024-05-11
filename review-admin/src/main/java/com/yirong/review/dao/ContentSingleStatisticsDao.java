package com.yirong.review.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.mapper.BaseMapper;
import com.yirong.review.entity.ContentSingleStatistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author songchuanfu
 */
@Mapper
@Component
public interface ContentSingleStatisticsDao extends BaseMapper<ContentSingleStatistics> {
    /**
     * 分页列表
     * @param page 分页对象
     * @param params 查询参数
     * @return  分页数据
     */
    List<ContentSingleStatistics> findList(Page<ContentSingleStatistics> page, @Param("r") Map<String, Object> params);

}
