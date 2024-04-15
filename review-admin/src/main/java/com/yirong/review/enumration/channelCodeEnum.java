package com.yirong.review.enumration;

import java.util.Arrays;
import java.util.Objects;

/**
 * @description: 账号回调的类型，与账号、渠道表字段channelCode值一致
 * @author:gaorenyao
 * @createTime:2021/8/24 14:02
 * @version:1.0
 */
public enum channelCodeEnum {

    WEIBO("weibo","微博"),
    TENGXUNNEWS("news.qq.com","腾讯新闻"),
    TIANYA("bbs.tianya.cn","天涯论坛"),
    SOHUNEWS("www.sohu.com","搜狐新闻"),
    THEPAPERNEWS("www.thepaper.cn","澎湃新闻"),
    WANGYINEWS("www.163.com","网易新闻"),
    BAIDUTIEBA("tieba.baidu.com","百度贴吧"),
    TOUTIAO("www.toutiao.com","今日头条");

    private String code;

    private String name;

    channelCodeEnum(String code, String name){
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

//    public static channelCodeEnum getByCode(String code) {
//        return Arrays.stream(values()).filter(e -> Objects.equals(code, e.code)).findFirst().orElse(WEIBO);
//    }
}
