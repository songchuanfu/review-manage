package com.yirong.review;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import com.yirong.review.util.FileUtils;
import com.yirong.review.util.SeleniumUtils;
import org.junit.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.time.Duration;
import java.util.*;

/**
 * 测试类
 *
 * @author songchuanfu
 * @date 2024/04/08 17:52
 **/

public class TestSoHuController {

    @Test
    public void sohuNews() throws Exception {
        String url = "https://www.sohu.com/a/770214132_267106?edtsign=591348EF0F289790DE471FD71AA9F0A1139284EF&edtcode=B%2F0R6ZjDCQmmM6gQGZq8VQa2oN2%2BAMpMDyHU9tYktFw%3D&scm=thor.282_14-200000.0.10006.&ace=2DF767E1398BB8563F18F2A178ACF1F50DAF3748&code=8p5ghsgjj5b&spm=smpc.home.top-news1.2.1712650173383fazAPpb_1467&_f=index_cpc_1_0";
        String account = "18050164315";
        String pwd = "Aa588988scf";
        String comment = "非常好，点赞啦啦。。。。。。。。。。。。。。。。。。";
        String fileDir = "C:\\mnt\\application\\file";

        WebDriver driver;
        driver = SeleniumUtils.getWebDriver("http://192.168.11.140:32769/wd/hub");
        driver.manage().window().maximize();
        driver.get(url);
        Thread.sleep(3000);

        publishSohuNews(account, pwd, comment, driver, fileDir);
    }

    /**
     * 搜狐新闻
     *
     * @param account 腾讯新闻账号
     * @param pwd     腾讯新闻密码
     * @param comment 评论
     * @throws Exception
     */
    private void publishSohuNews(String account, String pwd, String comment, WebDriver driver, String fileDir) throws Exception {

        try {
            // ((RemoteWebDriver)driver).findElementByCssSelector(".c-submit-btn-unlogin").click();//打开登录页面
            // 这里使用了CSS选择器来定位元素，你也可以使用其他定位策略，如id、xpath等
            WebElement loginButton = driver.findElement(By.cssSelector("a.login-sohu"));
            // 触发登录按钮点击事件
            loginButton.click();

            // 定位登录链接
            WebElement loginLink = driver.findElement(By.cssSelector("a[data-role='account-login']"));
            // 触发登录链接点击事件
            loginLink.click();

            // String js = "$(\".login-pop .title\").find(\"ul\").find(\"li\").eq(0).click()";//选择账号密码登入
            // ((JavascriptExecutor)driver).executeScript(js);
            ((RemoteWebDriver)driver).findElementByCssSelector(".user-input").sendKeys(account);//输入账号
            ((RemoteWebDriver)driver).findElementByCssSelector(".password-input").sendKeys(pwd);//输入密码
            ((RemoteWebDriver)driver).findElementByCssSelector(".login-bn").click();//点击登录
            Thread.sleep(3000);


            WebDriverWait wait = new WebDriverWait(driver, 10); // 等待最多10秒
            WebElement textarea = driver.findElement(By.xpath("//textarea[@placeholder='来说两句吧......']"));
            textarea.sendKeys(comment);

            // ((RemoteWebDriver)driver).findElementByCssSelector("textarea[placeholder='来说两句吧......']").sendKeys(comment);
            ((RemoteWebDriver)driver).findElementByCssSelector(".c-submit-btn").click();//点击发布
            Thread.sleep(1000);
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
            File file = FileUtil.writeBytes(((RemoteWebDriver)driver).getScreenshotAs(OutputType.BYTES), new File(pfileDir));
            driver.quit();//退出  ChromeDriver
        } catch (Exception e) {
            throw new Exception(e);
        } finally {
            if (driver != null) driver.quit();//退出  ChromeDriver
        }

    }


}
