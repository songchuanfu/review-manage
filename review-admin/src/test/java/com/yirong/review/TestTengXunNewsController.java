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

public class TestTengXunNewsController {

    @Test
    public void tengXunNewsTest() throws Exception {

        String url = "https://new.qq.com/rain/a/20220608A01CQD00";
        String accessToken = "{\"vqq_access_token\":\"D6F6D49B265B4AA1BBABD26623E12EB1\",\"vqq_openid\":\"C5D5AB81CD44B1E26DBF343E16A31DC2\"}";
        String comment = "非常好，点赞啦啦。。。。。。。。。。。。。。。。。。";
        String fileDir = "C:\\mnt\\application\\file";
        //app端链接：https://view.inews.qq.com/a/20220608A01CQD00?uid=137460210&chlid=news_news_top&c_buffer=aid%3D20220608A01CQD00%3Bappver%3D6.8.60%3Bts%3D1654649603426&sign=AAwVlkfZmkfhl4g40drP1isBwNWOGL0XyTnYJgqPwnj6euMapgSDt%2F4HlnICFrq1XsOhZJYwiOY2vxW5Tpq%3D&shareto=wx
        //PC端链接：https://new.qq.com/omn/20220608/20220608A01CQD00.html
        //如果是app端链接，需要转换成pc端链接
        if (url.startsWith("https://view.inews.qq.com")){
            int wIndex = url.indexOf("?");
            String subUrl = url;
            if (wIndex>0){
                subUrl = subUrl.substring(0,wIndex);//https://view.inews.qq.com/a/20220608A01CQD00
            }

            String id= subUrl.substring(subUrl.lastIndexOf("/")+1,subUrl.length());//20220608A01CQD00
            if (id.length()<=8){
                throw new Exception("腾讯新闻app端任务链接格式异常【url="+url+"");
            }
            String strDate = id.substring(0,8);

            url = "https://new.qq.com/omn/" +strDate + "/" + id + ".html";
        }


        WebDriver driver;
        driver = SeleniumUtils.getWebDriver("http://192.168.11.140:32769/wd/hub");
        driver.manage().window().maximize();

        driver.get(url);

        JSONObject jsonObject = JSONObject.parseObject(accessToken);

        Iterator iter = jsonObject.entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry entry = (Map.Entry) iter.next();
            Cookie cookie = new Cookie(entry.getKey().toString(),entry.getValue().toString(),".qq.com","/",new Date(9999,12,30));
            driver.manage().addCookie(cookie);
        }

        Thread.sleep(2000);
        driver.navigate().refresh();

        publishTengXunNews(url, comment, fileDir,  driver);
    }

    /**
     * 腾讯新闻
     * @param url 稿件链接
     * @param comment 评论
     * @throws Exception
     */
    private void publishTengXunNews(String url,String comment,String fileDir, WebDriver driver) throws Exception{

        try {

            Thread.sleep(5000);
            String id= url.substring(url.lastIndexOf("/")+1,url.length());//20220608A01CQD00.html
            if (id.indexOf("V") == 8){//视频稿
                ((JavascriptExecutor) driver).executeScript("window.scrollTo(0,document.getElementById(\"Comment\").scrollHeight+300)");
            }else{
                ((JavascriptExecutor) driver).executeScript("window.scrollTo(0,document.body.scrollHeight)");
            }
            Thread.sleep(1000);
            String handle = driver.getWindowHandle();
            //driver = driver.switchTo().frame("commentIframe");

            ((RemoteWebDriver)driver).findElementByClassName("qqcom-comment-send-input").sendKeys(comment);//输入评论
            ((RemoteWebDriver)driver).findElementByCssSelector("#qqcom-comment-root-send > div.qqcom-comment-area > div").click();//点击评论
            Thread.sleep(2000);
            //获取评论截屏，并把图片保存到服务器，关联当前任务处理反馈表
            fileDir = fileDir.endsWith("/") ? fileDir : fileDir + File.separator;
            String fileExt = ".png";
            String fileName = FileUtils.getFileName(fileExt);
            String filePath = "taskback/" + DateUtil.format(new Date(),"yyyy/MM/dd/");
            String pfileDir = FileUtils.getFileDir(fileDir, filePath+"/"+fileName);

            ((RemoteWebDriver)driver).findElementByCssSelector("#LeftTool > div > div > div > div:nth-child(3) > div > i").click();//打开我的评论
            driver = ((RemoteWebDriver)driver).switchTo().window(handle);
//            Thread.sleep(3000);
//            Long width = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollWidth");
//            Long height = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollHeight");
//            driver.manage().window().setSize(new Dimension(width.intValue(), height.intValue()));
            Thread.sleep(1000);
            File file = FileUtil.writeBytes(((RemoteWebDriver)driver).getScreenshotAs(OutputType.BYTES), new File(pfileDir));

            driver.quit();//退出  ChromeDriver


        }catch (Exception e){
            throw new Exception(e);
        }finally {
            if (driver != null)driver.quit();//退出  ChromeDriver
        }

    }



}
