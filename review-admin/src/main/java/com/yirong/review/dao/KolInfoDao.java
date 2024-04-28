package com.yirong.review.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.mapper.BaseMapper;
import com.yirong.review.entity.KolInfo;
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
public interface KolInfoDao extends BaseMapper<KolInfo> {
    /**
     * 分页列表
     * @param page 分页对象
     * @param params 查询参数
     * @return  分页数据
     */
    List<KolInfo> findList(Page<KolInfo> page, @Param("r") Map<String, Object> params);

}
