package com.yirong.review.dao;

import com.yirong.csp.common.mapper.BaseMapper;
import com.yirong.review.entity.MakeExecute;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MakeExecuteDao extends BaseMapper<MakeExecute> {
    List<MakeExecute> findMakeExecuteList(@Param("makeId") String makeId);
}
