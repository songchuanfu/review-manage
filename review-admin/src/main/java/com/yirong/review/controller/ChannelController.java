package com.yirong.review.controller;


import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.annotation.LoginUser;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.enumeration.CodeEnum;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.service.AbstractAdminService;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.Channel;
import com.yirong.review.service.IChannelService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.Map;

/**
 * @author hmq
 * @Company 福建亿榕信息技术有限公司
 * @since 2022/5/31
 */

@Api(tags = "渠道配置相关接口")
@Slf4j
@RestController
@RequestMapping("/task/channel")
public class ChannelController {

    @Autowired
    private IChannelService channelService;

//    @Autowired
//    private RedisRepository redisRepository;

    @Autowired
    private AbstractAdminService adminService;


    @ApiOperation(value = "查询列表", notes = "")
    @RequestMapping(value = "/findChannelList", method = RequestMethod.GET)
    @CspOperLog(description = "渠道配置-查询列表", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public PageResult findChannelList(@RequestParam Map<String, Object> params, @LoginUser(isFull = true) User user) {
        //查询当前用户信息
        user = adminService.findByUserName(user.getUserName());
        try {
            return channelService.findChannelList(params, user);
        } catch (Exception e) {
            log.error("查询异常", e);
            return PageResult.failed("查询异常");
        }
    }

    @ApiOperation(value = "新增或修改", notes = "")
    @PostMapping("/saveOrUpdateChannel")
    @CspOperLog(description = "新增或修改渠道配置", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.ADD)
    public Result<Channel> saveOrUpdateChannel(@LoginUser(isFull = true) User user, Channel channel) {
        //查询当前用户信息
        user = adminService.findByUserName(user.getUserName());
        try {
            Result result=channelService.saveOrUpdateChannel(channel,user);
            return result;
        }catch (Exception e){
            log.error("保存异常（" +channel.getChannelName() +"）",e);
            return Result.failed("保存异常");
        }
    }
    @ApiOperation("根据id查询渠道配置")
    @GetMapping("/selectById")
    @CspOperLog(description = "根据id查询渠道配置", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result<Channel> selectById(String id) {
        Channel entity = channelService.getById(id);
        return Result.succeedWith(entity, CodeEnum.SUCCESS.getCode(), "查询成功");
    }

    /**
     * 根据ID删除渠道（逻辑删除）
     * @param id
     * @return
     */
    @ApiOperation("根据id删除渠道")
    @PostMapping("/deleteById")
    @CspOperLog(description = "根据id删除渠道", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.DELETE)
    public Result<Channel> deleteById(String id, @LoginUser(isFull = true) User user) {
        try {
            if (StringUtils.isBlank(id)){
                return Result.failed("操作失败，参数id不能为空");
            }
            user = adminService.findByUserName(user.getUserName());
            Channel channel = channelService.getById(id);
            if (channel != null){
                channel.setDelStatus("1");
                channel.setUpdateTime(new Date());
                channel.setUpdateBy(user.getId());
                channelService.updateById(channel);
            }
            return Result.succeed("删除成功");
        } catch (Exception e) {
            log.error("删除异常（" +id +"）",e);
            return Result.failed("删除异常");
        }
    }
}
