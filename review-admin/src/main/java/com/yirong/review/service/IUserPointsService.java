package com.yirong.review.service;

import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.UserPoints;

import java.util.List;
import java.util.Map;

/**
 *
 *
 * @author songchuanfu
 * @date 2024/04/19 16:37
 **/
public interface IUserPointsService extends IBaseService<UserPoints> {

    void saveUserPoints(UserPoints UserPoints);

    void deleteByTaskId(String taskId, String userId);

    Result saveOrUpdateUserPoints(UserPoints UserPoints);

    boolean upDateUserPoints(UserPoints UserPoints);

    PageResult<UserPoints> listData(Map<String, Object> params);

    Integer queryUserScore(String userId);

    /**
     * 查询用户积分过期
     * @return
     */
    List<UserPoints> listPointsExpiration();

    /**
     * 积分排行榜
     * @param params
     * @return
     */
    PageResult<UserPoints> pointsOrderList(Map<String, Object> params);

    /**
     * 我的总积分
     * @param params
     * @return
     */
	UserPoints myPointTotal(Map<String, Object> params);

    List<UserPoints> queryUserScoreList(String id);
}
