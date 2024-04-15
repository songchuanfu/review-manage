package com.yirong.review.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.mapper.BaseMapper;
import com.yirong.review.entity.Account;
import com.yirong.review.entity.Channel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ChannelDao extends BaseMapper<Channel> {
    List<Channel> findChannelList(Page<Channel> page, @Param("r") Map<String, Object> params);

}
