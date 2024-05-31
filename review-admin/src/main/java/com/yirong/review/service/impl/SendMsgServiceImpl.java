package com.yirong.review.service.impl;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONObject;
import com.yirong.csp.common.service.impl.BaseServiceImpl;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.dao.SendMsgDao;
import com.yirong.review.entity.NoticeMsg;
import com.yirong.review.service.ISendMsgService;
import com.yirong.review.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;

@Service
@Slf4j
public class SendMsgServiceImpl extends BaseServiceImpl<SendMsgDao, NoticeMsg>  implements ISendMsgService {

    private final static String modular = "{模块}";
    private final static String title = "{题目}";

    @Value("${mas.url}")
    private String masUrl;

    @Value("${mas.appid}")
    private String masAppId;

    @Value("${mas.secretKey}")
    private String masSecretKey;

    @Value("${mas.ecName}")
    private String masEcName;

    @Value("${mas.sign}")
    private String massSign;

    @Value("${mas.appGxhLoginTitle}")
    private String appGxhLoginTitle;

    @Override
    public Result sendSms(NoticeMsg noticeMsg) {
        String content = noticeMsg.getMsgContent().replace(modular, noticeMsg.getModular()).replace(title, noticeMsg.getTitle());
        String mergeContent = StringUtil.isNullOrEmpty(appGxhLoginTitle) || content.startsWith(appGxhLoginTitle) ? content : "【" + appGxhLoginTitle + "】" + content;;
        String mac = DigestUtils.md5Hex(masEcName + masAppId + masSecretKey + noticeMsg.getMobile() + mergeContent + massSign);
        LinkedHashMap<Object, Object> msgMap = new LinkedHashMap<>();
        msgMap.put("ecName", masEcName);
        msgMap.put("appId", masAppId);
        msgMap.put("secretKey", masSecretKey);
        msgMap.put("mobiles", noticeMsg.getMobile());
        msgMap.put("content", mergeContent);
        msgMap.put("sign", massSign);
        msgMap.put("mac", mac);
        msgMap.put("addSerial", "");
        String jsonString = JSONObject.toJSONString(msgMap);
        log.info("发送短信请求参数：{}", jsonString);
        String base64String = Base64.encodeBase64String(jsonString.getBytes());
        // 发送短信请求
        String res = HttpRequest.post(masUrl).header("Content-Type", "application/json;charset=UTF-8").body(base64String).execute().body();
        boolean analysisRes = analysisRes(res);
        if (analysisRes) {
            return Result.succeed("短信发送成功");
        }
        return Result.failed("短信发送失败");
    }

    private boolean analysisRes(String res) {
        log.info("发送短信返回结果：{}", res);
        try{
            JSONObject jsonObject = JSONObject.parseObject(res);
            Boolean flag = jsonObject.getBoolean("success");
            if (flag == null || !flag) {
                return false;
            }
            return true;
        }catch (Exception e){
            log.error("解析短信返回结果异常：{}", e.getMessage());
            return false;
        }
    }
}
