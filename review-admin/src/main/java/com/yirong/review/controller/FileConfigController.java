package com.yirong.review.controller;

import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.FileConfig;
import com.yirong.review.service.IFileConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author hmq
 * @Company 福建亿榕信息技术有限公司
 * @since 2022/4/1
 */

@RestController
@RequestMapping("/file/config")
public class FileConfigController {

    @Autowired
    private IFileConfigService fileConfigService;

    /**
     * 根据条件查询
     * @param params
     * @return
     */
    @GetMapping("/list")
    public PageResult<?> list(@RequestParam Map<String,Object> params){
        return fileConfigService.findList(params);
    }


    /**
     * 更新数据
     * @param fileConfig
     * @return
     */
    @PostMapping("update")
    @CspOperLog(description = "上传业务配置", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.ADD)
    public Result<?> update(FileConfig fileConfig){
        return fileConfigService.update(fileConfig);
    }
}
