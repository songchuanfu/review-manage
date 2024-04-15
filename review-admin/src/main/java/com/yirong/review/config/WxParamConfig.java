package com.yirong.review.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class WxParamConfig {


    public static String openidUrl;


    public static String commonTokenUrl;


    public static String jsapiTicketUrl;


    public static String appId;


    public static String appSecret;

    @Value("${wx.openidUrl:https://api.weixin.qq.com/sns/oauth2/access_token}")
    public void setOpenidUrl(String openidUrl){
        this.openidUrl = openidUrl;
    }

    @Value("${wx.commonTokenUrl:https://api.weixin.qq.com/cgi-bin/token}")
    public void setCommonTokenUrl(String commonTokenUrl){
        this.commonTokenUrl = commonTokenUrl;
    }

    @Value("${wx.jsapiTicketUrl:https://api.weixin.qq.com/cgi-bin/ticket/getticket}")
    public void setJsapiTicketUrl(String jsapiTicketUrl){
        this.jsapiTicketUrl = jsapiTicketUrl;
    }

    @Value("${wx.appID:wx744515c952c91161}")
    public void setAppId(String appId){
        this.appId = appId;
    }

    @Value("${wx.appSecret:3745907b1170192069289f104c13eb33}")
    public void setAppSecret(String appSecret){
        this.appSecret = appSecret;
    }



}
