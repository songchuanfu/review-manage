package com.yirong.review.controller;

import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.NoticeMsg;
import com.yirong.review.service.ISendMsgService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 发送短信
 *
 * @author Administrator
 * @date 2024/05/31 11:31
 **/
@Api("手机验证码发送")
@RestController
@RequestMapping("/message/center")
public class SendMsgController {

    @Autowired
    private ISendMsgService sendMsgService;

    @ApiOperation("发送手机短信")
    @RequestMapping("/sendSms")
    @CspOperLog(description = "消息发送-发送手机短信", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result sendSms(@RequestBody NoticeMsg noticeMsg) {
        return sendMsgService.sendSms(noticeMsg);
    }


}
