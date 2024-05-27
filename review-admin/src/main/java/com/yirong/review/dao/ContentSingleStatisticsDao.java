package com.yirong.review.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.mapper.BaseMapper;
import com.yirong.review.entity.ContentSingleStatistics;
import com.yirong.review.entity.vo.ContentByOrgVO;
import com.yirong.review.entity.vo.ContentOrderVO;
import com.yirong.review.entity.vo.ContentTotal;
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

	/**
	 * 查询文章按组织发布文章数量排名列表
	 * @param params
	 * @return
	 */
	List<ContentByOrgVO> queryContentByOrgList(Page<ContentSingleStatistics> page, @Param("r") Map<String, Object> params);

	/**
	 * 查询文章按区域排名列表
	 * @param params
	 * @return
	 */
	List<ContentOrderVO> queryContentOrderList(Page<ContentSingleStatistics> page, @Param("r") Map<String, Object> params);

	ContentTotal queryContentTotal();
}
