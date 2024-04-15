package com.yirong.review.dao;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.mapper.BaseMapper;
import com.yirong.csp.common.vo.user.UserVo;
import com.yirong.review.entity.MakeManage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface MakeManageDao extends BaseMapper<MakeManage> {

    List<MakeManage> findMakeManageList(Page<MakeManage> page, @Param("r") Map<String, Object> params);

    List<MakeManage> findMakeExecuteBackList(Page<MakeManage> page, @Param("r") Map<String, Object> params);

}
