package com.yirong.review.dao;

import com.yirong.csp.common.mapper.BaseMapper;
import com.yirong.review.entity.FileBizType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface FileBizTypeDao extends BaseMapper<FileBizType> {


    /**
     * 查询所有
     * @return
     */
    List<FileBizType> findList(@Param("r") Map<String, Object> map);

    /**
     * 查询省网为空的所有数据
     * @return
     */
    List<FileBizType> findByEmptyProvince();

    int deleteByCondition(@Param("r") Map<String, Object> map);

}
