package com.yirong.review.util;

import com.yirong.review.enumration.channelCodeEnum;
import lombok.extern.slf4j.Slf4j;

/**
 * 任务链接渠道判断
 *
 * @author songchuanfu
 * @date 2024/04/28 17:40
 **/

@Slf4j
public class ChannelCodeUrlUtils {

    /**
     * 根据任务链接获取渠道编号
     * @param url
     * @return
     */
    public static String getChannelCodeByUrl(String url) {
        String result = "";
        if (url.startsWith("https://m.weibo.cn/")
                || url.startsWith("https://weibo.com/")) {//微博
            result = channelCodeEnum.WEIBO.getCode();
        }else if (url.indexOf("bbs.tianya.cn")>0){//天涯
            result = channelCodeEnum.TIANYA.getCode();
        }else if (url.startsWith("https://new.qq.com/")//腾讯新闻
                ||url.startsWith("https://view.inews.qq.com")){
            result = channelCodeEnum.TENGXUNNEWS.getCode();
        }else if (url.startsWith("https://www.sohu.com/")){//搜狐新闻网页版
            result = channelCodeEnum.SOHUNEWS.getCode();
        }else if (url.startsWith("https://www.thepaper.cn/")//澎湃新闻
                || url.startsWith("https://m.thepaper.cn")){
            result = channelCodeEnum.THEPAPERNEWS.getCode();
        }else if (url.startsWith("https://c.m.163.com/")//网易新闻
                || url.startsWith("https://www.163.com/")){
            result = channelCodeEnum.WANGYINEWS.getCode();
        }else if (url.indexOf("tieba.baidu.com")>0){//百度贴吧
            result = channelCodeEnum.BAIDUTIEBA.getCode();
        }else if (url.startsWith("https://www.toutiao.com/")//今日头条
                || url.startsWith("https://m.toutiao.com/")){
            result = channelCodeEnum.TOUTIAO.getCode();
        }

        return result;
    }
}
