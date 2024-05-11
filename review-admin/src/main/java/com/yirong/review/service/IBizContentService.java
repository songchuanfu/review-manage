package com.yirong.review.service;

import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.BizContent;

import java.util.Map;

/**
 * 敏感词接口
 *
 * @author songchuanfu
 * @date 2024/04/19 16:37
 **/
public interface IBizContentService extends IBaseService<BizContent> {
    void saveBizContent(BizContent BizContent);

    Result saveOrUpdateBizContent(BizContent BizContent);

    boolean upDateBizContent(BizContent BizContent);

    PageResult<BizContent> listData(Map<String, Object> params);


}
