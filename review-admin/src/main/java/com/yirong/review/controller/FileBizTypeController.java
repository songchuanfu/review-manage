package com.yirong.review.controller;

import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.annotation.LoginUser;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.FileBizType;
import com.yirong.review.service.IFileBizTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author hmq
 * @Company 福建亿榕信息技术有限公司
 * @since 2022/4/1
 */

@RestController
@RequestMapping("/file/biz")
public class FileBizTypeController {

    @Autowired
    private IFileBizTypeService fileBizTypeService;

    /**
     * 保存
     * @param fileBizType
     * @return
     */
    @PostMapping("/saveAndUpdateFileBiz")
    @CspOperLog(description = "上传类型文件配置", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.ADD)
    public Result<?> saveAndUpdateFileBiz(@LoginUser User user, FileBizType fileBizType){
        return fileBizTypeService.saveOrUpdateFileBiz(user,fileBizType);
    }

    /**
     * 根据ID删除
     * @param id
     * @return
     */
    @GetMapping("/deleteById")
    @CspOperLog(description = "上传类型文件配置删除", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.DELETE)
    public Result<?> deleteById(@LoginUser User user, String id){
        return fileBizTypeService.deleteById(user,id);
    }

    /**
     * 获取所有数据
     * @return
     */
    @GetMapping("/list")
    public List<FileBizType> list(@LoginUser User user){
        return fileBizTypeService.getList(user);
    }

    /**
     * 初始化类型配置
     * @param user
     * @return
     */
    @GetMapping("/addFileBizInit")
    @CspOperLog(description = "上传类型文件配置", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.ADD)
    public Result<?> addFileBizInit(@LoginUser User user){
        return fileBizTypeService.addFileBizInit(user);
    }

}
