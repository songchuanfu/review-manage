package com.yirong.review.service;

import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.SensitiveWord;

import java.util.Map;

/**
 * 敏感词接口
 *
 * @author songchuanfu
 * @date 2024/04/19 16:37
 **/
public interface ISensitiveWordService extends IBaseService<SensitiveWord> {
    void saveSensitiveWord(SensitiveWord sensitiveWord);

    Result saveOrUpdateSensitiveWord(SensitiveWord sensitiveWord);

    boolean upDateSensitiveWord(SensitiveWord sensitiveWord);

    PageResult<SensitiveWord> listData(Map<String, Object> params);


}
