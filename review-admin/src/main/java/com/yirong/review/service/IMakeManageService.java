package com.yirong.review.service;


import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.review.entity.MakeManage;

import java.util.Map;

public interface IMakeManageService extends IBaseService<MakeManage> {

    PageResult findMakeManageList(Map<String, Object> params, User user) throws Exception;

    MakeManage saveOrUpdateMakeManage(MakeManage makeManage, User user, ITaskFileService taskFileService);

    PageResult findMakeExecuteBackList(Map<String, Object> params, User user) throws Exception;

    PageResult<MakeManage> listData(Map<String, Object> params);

}
