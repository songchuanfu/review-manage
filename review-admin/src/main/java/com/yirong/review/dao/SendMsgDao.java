package com.yirong.review.dao;

import com.yirong.csp.common.mapper.BaseMapper;
import com.yirong.review.entity.NoticeMsg;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Component;

/**
 * @author songchuanfu
 */
@Mapper
@Component
public interface SendMsgDao extends BaseMapper<NoticeMsg> {


}
