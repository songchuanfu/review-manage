package com.yirong.review.dao;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.mapper.BaseMapper;
import com.yirong.review.entity.FileConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface FileConfigDao extends BaseMapper<FileConfig> {

    List<FileConfig> findList(Page<FileConfig> page, @Param("r") Map<String, Object> params);

    int insertBatch(@Param("list") List<FileConfig> list);

    int deleteBatchBizId(@Param("bizId") String id);

    FileConfig findByCondition(@Param("r") Map<String, Object> params);

    /**
     * 根据业务类型ID获取信息
     * @param bizId
     * @return
     */
    List<FileConfig> findByBizId(String bizId);

    /**
     * 根据bizid和文件后缀获取
     * @param bizId
     * @param fileExt
     * @return
     */
    List<FileConfig> findByBizIdAndAllows(@Param("bizId") String bizId, @Param("fileExt") String fileExt);

}
