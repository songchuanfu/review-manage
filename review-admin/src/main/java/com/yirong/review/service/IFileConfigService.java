package com.yirong.review.service;

import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.FileConfig;

import java.util.List;
import java.util.Map;

public interface IFileConfigService extends IBaseService<FileConfig> {


    /**
     * 根据条件分页查询
     * @param params
     * @return
     */
    PageResult<?> findList(Map<String, Object> params);
    
    /**
     * 更新数据
     * @param fileConfig
     * @return
     */
    Result<?> update(FileConfig fileConfig);

    /**
     * 根据bizId获取值
     * @param bizId
     */
    List<FileConfig> findByBizId(String bizId);
    /**
     * 
     * @param params
     * @return
     */
    FileConfig selectFileConfig(Map<String, Object> params);


}
