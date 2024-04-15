package com.yirong.review;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import com.yirong.review.util.FileUtils;
import com.yirong.review.util.SeleniumUtils;
import org.junit.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.io.File;
import java.util.*;

/**
 * 测试类
 *
 * @author songchuanfu
 * @date 2024/04/08 17:52
 **/

public class TestTouTiaoController {

    @Test
    public void touTiaoTest() throws Exception {
        String url = "https://www.toutiao.com/article/7355752815547695654/?log_from=2edcc2558c62f_1712735340686";
        String sessionId = "658fd16fc43202a7b56429ca96322598";
        String comment = "非常好，点赞啦啦。。。。。。。。。。。。。。。。。。";
        String fileDir = "C:\\mnt\\application\\file";

        WebDriver driver;
        driver = SeleniumUtils.getWebDriver("http://192.168.11.140:32769/wd/hub");
        driver.manage().window().maximize();

        int whIndex = url.indexOf("?");
        if (whIndex > 0) {
            url = url.substring(0, whIndex);
        }
        driver.get(url);
        Thread.sleep(1000);
        Cookie cookie = new Cookie("sessionid", sessionId, ".toutiao.com", "/", new Date(9999, 12, 30));
        driver.manage().addCookie(cookie);

        driver.navigate().refresh();

        Thread.sleep(3000);

        publishTouTiao(comment, driver, fileDir);
    }

    /**
     *
     *
     * @param comment     评论
     * @throws Exception
     */
    private void publishTouTiao(String comment, WebDriver driver, String fileDir) throws Exception {
        try {

            ((RemoteWebDriver) driver).findElementByCssSelector(".comment-textarea").sendKeys(comment);
            ((RemoteWebDriver) driver).findElementByCssSelector(".submit-btn").click();//点击发布
            Thread.sleep(1000);
            //获取评论截屏，并把图片保存到服务器，关联当前任务处理反馈表
            fileDir = fileDir.endsWith("/") ? fileDir : fileDir + File.separator;
            String fileExt = ".png";
            String fileName = FileUtils.getFileName(fileExt);
            String filePath = "taskback/" + DateUtil.format(new Date(), "yyyy/MM/dd/");
            String pfileDir = FileUtils.getFileDir(fileDir, filePath+"/"+fileName);

            File file = FileUtil.writeBytes(((RemoteWebDriver)driver).getScreenshotAs(OutputType.BYTES), new File(pfileDir));

            driver.quit();//退出  ChromeDriver

            //saveFileInfo(fileName,filePath,fileExt,file.length(),backId,excuteBackTable,userId);//保存文件表数据
        } catch (Exception e) {
            throw new Exception(e);
        } finally {
            if (driver != null) driver.quit();//退出  ChromeDriver
        }

    }



}
