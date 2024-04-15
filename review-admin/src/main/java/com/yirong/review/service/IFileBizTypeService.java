package com.yirong.review.service;


import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.FileBizType;

import java.util.List;
import java.util.Map;


public interface IFileBizTypeService extends IBaseService<FileBizType> {

    /**
     * 更新或删除操作
     * @param fileBizType
     * @return
     */
    Result<?> saveOrUpdateFileBiz(User user, FileBizType fileBizType);


    /**
     * 根据ID删除数据
     * @param id
     * @return
     */
    Result<?> deleteById(User user, String id);

    /**
     * a获取所有数据
     * @return
     */
    List<FileBizType> list(Map<String, Object> map);

    /**
     * 初始化配置
     * @param user
     * @return
     */
    Result<?> addFileBizInit(User user);

    /**
     * 获取列表数据
     * @param user
     * @return
     */
    List<FileBizType> getList(User user);
}
