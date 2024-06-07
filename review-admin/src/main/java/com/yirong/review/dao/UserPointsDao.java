package com.yirong.review.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.mapper.BaseMapper;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.review.entity.UserPoints;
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
public interface UserPointsDao extends BaseMapper<UserPoints> {
    /**
     * 分页列表
     * @param page 分页对象
     * @param params 查询参数
     * @return  分页数据
     */
    List<UserPoints> findList(Page<UserPoints> page, @Param("r") Map<String, Object> params);

	/**
	 * 根据用户id查询总分
	 * @param userId
	 * @return
	 */
	Integer queryUserScore(String userId);


	List<UserPoints> queryUserScoreList(String userId);
	/**
	 * 查询到期积分，前三天
	 * @return
	 */
	List<UserPoints> listPointsExpiration();

	/**
	 * 积分排行榜
	 * @return
	 */
	List<UserPoints> pointsOrderList(Page<UserPoints> page, @Param("r") Map<String, Object> params);
}
