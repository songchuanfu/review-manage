package com.yirong.review.service;

import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.AnnocemRecord;

import java.util.Map;

/**
 * 
 *
 * @author songchuanfu
 * @date 2024/04/19 16:37
 **/
public interface IAnnocemRecordService extends IBaseService<AnnocemRecord> {
    void saveAnnocemRecord(AnnocemRecord AnnocemRecord);

    Result saveOrUpdateAnnocemRecord(AnnocemRecord AnnocemRecord);

    boolean upDateAnnocemRecord(AnnocemRecord AnnocemRecord);

    PageResult<AnnocemRecord> listData(Map<String, Object> params);


}
