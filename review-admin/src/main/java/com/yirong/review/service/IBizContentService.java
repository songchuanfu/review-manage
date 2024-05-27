package com.yirong.review.service;

import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.BizContent;

import java.util.Map;

/**
 * 文章管理接口
 *
 * @author songchuanfu
 * @date 2024/04/19 16:37
 **/
public interface IBizContentService extends IBaseService<BizContent> {
    void saveBizContent(BizContent BizContent);

    Result saveOrUpdateBizContent(BizContent BizContent);

    boolean upDateBizContent(BizContent BizContent);

    PageResult<BizContent> listData(Map<String, Object> params);


	/**
	 * 点赞接口实现
	 * @param content
	 * @return
	 */
	boolean contentLikes(BizContent content);

	/**
	 * 分享接口实现
	 * @param content
	 * @return
	 */
	boolean contentShares(BizContent content);
}
