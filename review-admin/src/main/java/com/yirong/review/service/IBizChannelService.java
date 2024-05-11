package com.yirong.review.service;

import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.BizChannel;

import java.util.Map;

/**
 * 内容栏目
 *
 * @author songchuanfu
 * @date 2024/04/19 16:37
 **/
public interface IBizChannelService extends IBaseService<BizChannel> {
    void saveBizChannel(BizChannel BizChannel);

    Result saveOrUpdateBizChannel(BizChannel BizChannel);

    boolean upDateBizChannel(BizChannel BizChannel);

    PageResult<BizChannel> listData(Map<String, Object> params);


}
