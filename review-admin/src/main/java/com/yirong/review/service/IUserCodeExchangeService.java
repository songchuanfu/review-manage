package com.yirong.review.service;

import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.UserCodeExchange;

import java.util.Map;

/**
 *
 *
 * @author songchuanfu
 * @date 2024/04/19 16:37
 **/
public interface IUserCodeExchangeService extends IBaseService<UserCodeExchange> {

    void saveUserCodeExchange(UserCodeExchange UserCodeExchange);

    Result saveOrUpdateUserCodeExchange(UserCodeExchange UserCodeExchange);

    boolean upDateUserCodeExchange(UserCodeExchange UserCodeExchange);

    PageResult<UserCodeExchange> listData(Map<String, Object> params);


}
