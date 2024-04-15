package com.yirong.review.service;


import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.Account;

import java.util.Map;


public interface IAccountService extends IBaseService<Account> {
    PageResult findAccountList(Map<String, Object> params, User user) throws Exception;

    Result saveOrUpdateAccount(Account account, User user) throws Exception;
}
