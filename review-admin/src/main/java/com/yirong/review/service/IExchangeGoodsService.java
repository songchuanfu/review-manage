package com.yirong.review.service;

import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.ExchangeGoods;

import java.util.Map;

/**
 *
 *
 * @author songchuanfu
 * @date 2024/04/19 16:37
 **/
public interface IExchangeGoodsService extends IBaseService<ExchangeGoods> {

    void saveExchangeGoods(ExchangeGoods ExchangeGoods);

    Result saveOrUpdateExchangeGoods(ExchangeGoods ExchangeGoods);

    boolean upDateExchangeGoods(ExchangeGoods ExchangeGoods);

    PageResult<ExchangeGoods> listData(Map<String, Object> params);


}
