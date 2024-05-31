package com.yirong.review.service;

import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.BizUserInfo;

import java.util.Map;

/**
 *
 *
 * @author songchuanfu
 * @date 2024/04/19 16:37
 **/
public interface IBizUserInfoService extends IBaseService<BizUserInfo> {
    void saveBizUserInfo(BizUserInfo BizUserInfo);

    Result saveOrUpdateBizUserInfo(BizUserInfo BizUserInfo);

    boolean upDateBizUserInfo(BizUserInfo BizUserInfo);

    PageResult<BizUserInfo> listData(Map<String, Object> params, User user);


}
