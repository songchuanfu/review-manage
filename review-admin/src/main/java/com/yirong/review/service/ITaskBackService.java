package com.yirong.review.service;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.review.entity.*;

import java.util.List;
import java.util.Map;


public interface ITaskBackService extends IBaseService<TaskBack> {
    TaskBack selectByTaskAndUserId(String excuteBackTable, String taskid, String userid);

    TaskBack selectById(String excuteBackTable, String id);

    List<TaskBack> selectByTaskId(Page<TaskBack> page, Map<String, Object> params);

    List<TaskBack> getBackCountByTaskId(String excuteBackTable, String taskId);

    List<TaskBackFile> selectFileByBackId(String fileExcuteBackTable, String backid);

    TaskBack saveOrUpdateBack(TaskBack taskBack, User user, String excuteBackTable);

    void saveBackEs(List<TaskExecute> taskExecuteList,TaskManage taskManage);

    void delBackEs(String taskId)throws Exception;

    void updateBackEs(TaskBack taskBack)throws Exception;

    PageResult<TaskBack> listData(Map<String, Object> params);

	List<TaskBack> personList(Page<StatisField> page, Map<String, Object> todoParams);
    
    List<TaskBack> personListGroupUnitId(Page<StatisField> page, Map<String, Object> todoParams);
}
