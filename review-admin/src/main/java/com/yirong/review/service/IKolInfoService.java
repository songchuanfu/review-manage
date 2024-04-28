package com.yirong.review.service;

import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.KolInfo;

import java.util.Map;

/**
 * KOL信息接口
 *
 * @author songchuanfu
 * @date 2024/04/19 16:37
 **/
public interface IKolInfoService extends IBaseService<KolInfo> {
    void saveKolInfo(KolInfo kolInfo);

    Result saveOrUpdateKolInfo(KolInfo kolInfo);

    boolean upDateKolInfo(KolInfo kolInfo);

    PageResult<KolInfo> listData(Map<String, Object> params);


}
