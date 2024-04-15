package com.yirong.review.service;


import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.review.entity.StatisField;
import com.yirong.review.entity.TaskManage;
import com.yirong.review.entity.vo.ReviewOrgVo;

import java.util.List;
import java.util.Map;

public interface ITaskManageService extends IBaseService<TaskManage> {

    PageResult findTaskManageList(Map<String, Object> params, User user) throws Exception;

    PageResult getTotalGroupByUnitId(Map<String, Object> params) throws Exception;

    PageResult getTotalGroupByUserId(Map<String, Object> params) throws Exception;
    List<StatisField> getRwqkGroupByExecuteStatus()throws Exception;

    TaskManage saveOrUpdateTaskManage(TaskManage taskManage, User user,ITaskFileService taskFileService);

    PageResult findTaskExecuteBackList(Map<String, Object> params, User user) throws Exception;

    List<Object> orgUserTreeDataByNode(String id, String roleCode,boolean isUser);

    List<Object> userCountByRoleCode(String orgId);
}
