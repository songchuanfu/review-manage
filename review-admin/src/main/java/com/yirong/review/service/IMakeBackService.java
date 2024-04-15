package com.yirong.review.service;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.review.entity.*;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;


public interface IMakeBackService extends IBaseService<MakeBack> {
    PageResult findMakeBackList(Map<String, Object> params, User user) throws Exception;

    MakeBack selectByMakeAndUserId(String makeid, String userid);
    PageResult getCountGroupByUnitId(Map<String, Object> params) throws Exception;
    List<MakeBack> selectByMakeId(Page<MakeBack> page, Map<String, Object> params);
    List<StatisField> getMakeGroupByUnitId(Map<String, Object> params) throws Exception;
    List<StatisField> getMakeGroupByUserId(Map<String, Object> params) throws Exception;
    List<MakeBack> getBackCountByMakeId(String makeId);
    MakeBack saveOrUpdateBack(MakeBack makeBack, User user);
    User getUserInfoById(User user);

    int deleteDataByMakeId(String makeId);

    MakeBack getSaveMakeBack(MakeManage makeManage,User user,String makeExecuteId);
    void saveBackEs(List<MakeExecute> makeExecuteList, MakeManage makeManage);

    void delBackEs(String makeId)throws Exception;

    void updateBackEs(MakeBack makeBack)throws Exception;
}
