package com.yirong.review.service;

import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.UserAuth;

import java.util.Map;

/**
 * 用户认证接口
 *
 * @author songchuanfu
 * @date 2024/04/19 16:37
 **/
public interface IUserAuthService extends IBaseService<UserAuth> {
    void saveUserAuth(UserAuth UserAuth);

    Result saveOrUpdateUserAuth(UserAuth UserAuth);

    boolean upDateUserAuth(UserAuth UserAuth);

    PageResult<UserAuth> listData(Map<String, Object> params);


}
