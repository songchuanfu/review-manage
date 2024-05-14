package com.yirong.review.service;

import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.BizUserPurchaseInfo;

import java.util.Map;

/**
 *
 *
 * @author songchuanfu
 * @date 2024/04/19 16:37
 **/
public interface IBizUserPurchaseInfoService extends IBaseService<BizUserPurchaseInfo> {
    void saveBizUserPurchaseInfo(BizUserPurchaseInfo BizUserPurchaseInfo);

    Result saveOrUpdateBizUserPurchaseInfo(BizUserPurchaseInfo BizUserPurchaseInfo);

    boolean upDateBizUserPurchaseInfo(BizUserPurchaseInfo BizUserPurchaseInfo);

    PageResult<BizUserPurchaseInfo> listData(Map<String, Object> params);


}
