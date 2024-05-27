package com.yirong.review.service;

import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.ContentSingleStatistics;
import com.yirong.review.entity.vo.ContentByOrgVO;
import com.yirong.review.entity.vo.ContentOrderVO;
import com.yirong.review.entity.vo.ContentTotal;

import java.util.Map;

/**
 * 统计
 *
 * @author songchuanfu
 * @date 2024/04/19 16:37
 **/
public interface IContentSingleStatisticsService extends IBaseService<ContentSingleStatistics> {
    void saveContentSingleStatistics(ContentSingleStatistics ContentSingleStatistics);

    Result saveOrUpdateContentSingleStatistics(ContentSingleStatistics ContentSingleStatistics);

    boolean upDateContentSingleStatistics(ContentSingleStatistics ContentSingleStatistics);

    PageResult<ContentSingleStatistics> listData(Map<String, Object> params);

	PageResult<ContentByOrgVO> queryContentByOrgList(Map<String, Object> params);

	PageResult<ContentOrderVO> queryContentOrderList(Map<String, Object> params);

	ContentTotal queryContentTotal();
}
