package com.yirong.review.service;


import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.Account;
import com.yirong.review.entity.Channel;

import java.util.Map;


public interface IChannelService extends IBaseService<Channel> {
    PageResult findChannelList(Map<String, Object> params, User user) throws Exception;

    Result saveOrUpdateChannel(Channel channel, User user) throws Exception;
}
