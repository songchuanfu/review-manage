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

public class TestThepapeNewsController {

    @Test
    public void thepaperNewsTest() throws Exception {

        String url = "https://www.thepaper.cn/newsDetail_forward_26980008";
        String accessToken = "{\"PAPER_WWW_LOGIN\":\"1\",\"tpLogTok\":\"eyJhbGciOiJFUzI1NiJ9.eyJzdWIiOiI2OTM0ODY2IiwiaXNzIjoidXNlciIsImlhdCI6MTcxMjUwODAyNCwiZXhwIjoxNzQ0MDQ0MDI0fQ.uExtqm-wbkyrZZV4k7UhJLm5JQi_jIGFiCFa8wTPOQIRo7f8nk8SJioGxp6csEgJRDqYybXOwoeE7ixqMF8X6A\"}";
        String comment = "111222非常好，点赞啦啦。。。。。。。。。。。。。。。。。。";
        String fileDir = "C:\\mnt\\application\\file";
        //如果是app端链接，需要转换成pc端链接
        if (url.startsWith("https://m.thepaper.cn/")){
            url = url.replaceAll("https://m.thepaper.cn","https://www.thepaper.cn");
        }

        WebDriver driver;
        driver = SeleniumUtils.getWebDriver("http://192.168.11.140:32769/wd/hub");
        driver.manage().window().maximize();

        driver.get(url);
        Thread.sleep(3000);
        JSONObject jsonObject = JSONObject.parseObject(accessToken);

        Thread.sleep(2000);
        Iterator iter = jsonObject.entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry entry = (Map.Entry) iter.next();
            Cookie cookie = new Cookie(entry.getKey().toString(),entry.getValue().toString(),".thepaper.cn","/",new Date(9999,12,30));
            driver.manage().addCookie(cookie);
        }

        Thread.sleep(2000);
        driver.navigate().refresh();

        publishThepaperNews(comment, fileDir, driver);
    }

    /**
     * 澎湃新闻
     * @param comment 评论
     * @throws Exception
     */
    private void publishThepaperNews(String comment,String fileDir,WebDriver driver) throws Exception{

        try {

            Thread.sleep(3000);
            ((RemoteWebDriver)driver).findElementById("comment").sendKeys(comment);
            ((RemoteWebDriver)driver).findElementByCssSelector(".index_submit__iSwPL").click();//点击发布
            Thread.sleep(3000);
            //获取评论截屏，并把图片保存到服务器，关联当前任务处理反馈表
            fileDir = fileDir.endsWith("/") ? fileDir : fileDir + File.separator;
            String fileExt = ".png";
            String fileName = FileUtils.getFileName(fileExt);
            String filePath = "taskback/" + DateUtil.format(new Date(),"yyyy/MM/dd/");
            String pfileDir = FileUtils.getFileDir(fileDir, filePath+"/"+fileName);

//            Thread.sleep(3000);
//            Long width = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollWidth");
//            Long height = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollHeight");
//            driver.manage().window().setSize(new Dimension(width.intValue(), height.intValue()));
            Thread.sleep(1000);
            List<WebElement> elementList = ((RemoteWebDriver)driver).findElementsByCssSelector(".comment_title");//定位到新评论元素
            if (elementList != null && elementList.size()>1){
                String js = "window.scrollTo(0,document.querySelectorAll(\".comment_title\")[1].offsetTop-100)";
                ((JavascriptExecutor) driver).executeScript(js);
            }
            File file = FileUtil.writeBytes(((RemoteWebDriver)driver).getScreenshotAs(OutputType.BYTES), new File(pfileDir));

            driver.quit();//退出  ChromeDriver

        }catch (Exception e){
            throw new Exception(e);
        }finally {
            if(driver != null)driver.quit();//退出  ChromeDriver
        }

    }


}
