package com.yirong.review;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yirong.csp.common.utils.IpUtils;
import com.yirong.review.constant.WeiboGlobeConstants;
import com.yirong.review.util.FileUtils;
import com.yirong.review.util.SeleniumUtils;
import com.yirong.review.util.StringUtil;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.junit.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.remote.RemoteWebDriver;
import weibo4j.Comments;
import weibo4j.model.Comment;

import java.io.File;
import java.util.*;

/**
 * 测试类
 *
 * @author songchuanfu
 * @date 2024/04/08 17:52
 **/

public class TestWeiBoController {

    @Test
    public void getWeibo() throws Exception {
        String accessToken = "2.00RY9nUCyYQ8MD1f9f95ec55ZRRe6B";
        //String url = "https://weibo.com/1816492974/O8Mpkj3Yy"; // 不支持
        String url = "https://m.weibo.cn/detail/5020626043797647";
        if (StringUtil.isNullOrEmpty(accessToken)) {

        } else {
            //获取微博id
            String articleId = getWeiBoArticleId(url);
            // ip
            String rip = IpUtils.getServerIp();
            System.out.println("客户端IP: " + rip);
            //设置评论人
            Comments cm = new Comments(WeiboGlobeConstants.BASE_URL, accessToken);
            //创建评论
            Comment co = cm.createComment("已经评论、已经点赞7676", articleId, rip);
            System.out.println("微博自动反馈信息：" + co.toString());
        }
    }

    /**
     * 获取微博id
     *
     * @param url
     * @return
     * @throws Exception
     */
    public static String getWeiBoArticleId(String url) throws Exception {
        String articleId = "";
        if (url.indexOf("?") > -1) {
            url = url.substring(0, url.indexOf("?"));//url存在问号，截取问号左边的字符串
        }
        if (url.startsWith("https://m.weibo.cn/")) {//微博app链接https://m.weibo.cn/2810373291/4772556316346388?
            articleId = url.substring(url.lastIndexOf("/") + 1);
        } else if (url.startsWith("https://weibo.com/")) {//微博网页版链接https://weibo.com/6171674423/LvgOUDcFI?
            String webWeiboId = url.substring(url.lastIndexOf("/") + 1);
            OkHttpClient client = new OkHttpClient().newBuilder()
                    .followRedirects(false)
                    .build();
            Request request = new Request.Builder()
                    .url("https://weibo.com/ajax/statuses/show?id=" + webWeiboId)
                    .method("GET", null)
//                    .addHeader("Cookie", "XSRF-TOKEN=xzU3IqwWVfAByokyQZNnUtMZ")
                    .build();
            Response response = client.newCall(request).execute();
            int statusCode = response.code();
            if (statusCode != 200) {

            } else {
                String reponseContent = response.body().string();

                JSONObject jsonObject = JSON.parseObject(reponseContent);
                articleId = jsonObject.getString("idstr");

            }
        }

        return articleId;
    }


}
