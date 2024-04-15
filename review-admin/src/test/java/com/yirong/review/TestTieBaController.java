package com.yirong.review;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSONObject;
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

public class TestTieBaController {
    @Test
    public void baiduTiebaTest() throws Exception {
        String url = "https://tieba.baidu.com/p/8970767388";
        String accessToken = "{\"STOKEN\":\"f1506c13c388e5ac48bd151f95d283f41ba140be01da2a4a2c96b03f465f4f6c\",\"BDUSS\":\"3MxWlJ6ZHpkMmkwLXdEQ051Z3IzblRNRFMzOEVjWERwU0VYa0lRTTByNUtuQmRtSVFBQUFBJCQAAAAAAAAAAAEAAADooWQfsKG4o7jnuOcyMDExAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAEoP8GVKD~BlT\"}";
        String comment = "非常好，点赞啦啦。。。。。。。。。。。。。。。。。。";
        String fileDir = "C:\\mnt\\application\\file";

        WebDriver driver;
        driver = SeleniumUtils.getWebDriver("http://192.168.11.140:32769/wd/hub");
        driver.manage().window().maximize();

        int whIndex = url.indexOf("?");
        if (whIndex>0){
            url = url.substring(0,whIndex);
        }
        driver.get(url);
        Thread.sleep(3000);
        JSONObject jsonObject = JSONObject.parseObject(accessToken);

        Iterator iter = jsonObject.entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry entry = (Map.Entry) iter.next();
            String keyName = entry.getKey().toString();
            String domain = keyName.equalsIgnoreCase("STOKEN") ? ".tieba.baidu.com" : ".baidu.com";
            Cookie cookie = new Cookie(keyName, entry.getValue().toString(), domain, "/", new Date(9999, 12, 30));
            driver.manage().addCookie(cookie);
        }

        driver.navigate().refresh();
        Thread.sleep(1000);

        publishBaiduTieba(url, comment, driver, fileDir);
    }

    /**
     * 百度贴吧
     *
     * @param url     稿件链接
     * @param comment 评论
     * @throws Exception
     */
    private void publishBaiduTieba(String url, String comment, WebDriver driver, String fileDir) throws Exception {

        try {

            ((RemoteWebDriver) driver).findElementById("quick_reply").click();//点击回复
            Thread.sleep(2000);
            String inputJs = "$(\"#ueditor_replace\").append('" + comment + "')";
            ((JavascriptExecutor) driver).executeScript(inputJs);
            Thread.sleep(1000);
            ((RemoteWebDriver) driver).findElementByCssSelector(".poster_submit").click();//点击发布
            Thread.sleep(4000);
            driver.navigate().refresh();//刷新页面避免，获取尾页出现错误
            Thread.sleep(1000);
            String js = "return $(\"#thread_theme_7 ul li\").eq(1).find(\"span\").eq(1).text()";
            Object countPages = ((JavascriptExecutor) driver).executeScript(js);//页数
            if (!countPages.equals("1")) {
                driver.get(url + "?pn=" + countPages);//跳转尾页
                Thread.sleep(1000);
            }
            ((RemoteWebDriver) driver).findElementById("quick_reply").click();//跳转到回复
            Thread.sleep(1000);
            //获取评论截屏，并把图片保存到服务器，关联当前任务处理反馈表
            fileDir = fileDir.endsWith("/") ? fileDir : fileDir + File.separator;
            String fileExt = ".png";
            String fileName = FileUtils.getFileName(fileExt);
            String filePath = "taskback/" + DateUtil.format(new Date(), "yyyy/MM/dd/");
            String pfileDir = FileUtils.getFileDir(fileDir, filePath + "/" + fileName);

//            Long width = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollWidth");
//            Long height = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollHeight");
//            driver.manage().window().setSize(new Dimension(width.intValue(), height.intValue()));
//            Thread.sleep(1000);
            File file = FileUtil.writeBytes(((RemoteWebDriver) driver).getScreenshotAs(OutputType.BYTES), new File(pfileDir));

            driver.quit();//退出  ChromeDriver

        } catch (Exception e) {
            throw new Exception(e);
        } finally {
            if (driver != null) driver.quit();//退出  ChromeDriver
        }

    }


    @Test
    public void wangYiNewsTest() throws Exception {
        String url = "https://tieba.baidu.com/p/8970767388";
        String accessToken = "3MxWlJ6ZHpkMmkwLXdEQ051Z3IzblRNRFMzOEVjWERwU0VYa0lRTTByNUtuQmRtSVFBQUFBJCQAAAAAAAAAAAEAAADooWQfsKG4o7jnuOcyMDExAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAEoP8GVKD~BlT";
        String comment = "非常好，点赞啦啦。。。。。。。。。。。。。。。。。。";
        String fileDir = "C:\\mnt\\application\\file";

        WebDriver driver;
        driver = SeleniumUtils.getWebDriver("http://192.168.11.140:32769/wd/hub");
        driver.manage().window().maximize();
        //如果是app端链接，需要转换成pc端链接
        if (url.startsWith("https://c.m.163.com/")){
            getWangyiPcUrl(driver,url);
        }else{
            driver.get(url);
        }

        Cookie cookie = new Cookie("NTES_SESS",accessToken,".163.com","/",new Date(9999,12,30));
        driver.manage().addCookie(cookie);
        driver.navigate().refresh();
        Thread.sleep(3000);

        publishWangYiNews(comment, driver, fileDir);
    }

    /**
     * 网易新闻
     * @param comment 评论
     * @throws Exception
     */
    private void publishWangYiNews(String comment, WebDriver driver, String fileDir) throws Exception{
        try {
            ((RemoteWebDriver)driver).findElementByCssSelector(".js-cnt-box").sendKeys(comment);
            //获取评论截屏，并把图片保存到服务器，关联当前任务处理反馈表
            fileDir = fileDir.endsWith("/") ? fileDir : fileDir + File.separator;
            String fileExt = ".png";
            String fileName = FileUtils.getFileName(fileExt);
            String filePath = "taskback/" + DateUtil.format(new Date(),"yyyy/MM/dd/");
            String pfileDir = FileUtils.getFileDir(fileDir, filePath+"/"+fileName);

            Long width = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollWidth");
            Long height = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollHeight");
            driver.manage().window().setSize(new Dimension(width.intValue(), height.intValue()));
            Thread.sleep(1000);
            File file = FileUtil.writeBytes(((RemoteWebDriver)driver).getScreenshotAs(OutputType.BYTES), new File(pfileDir));

            ((RemoteWebDriver)driver).findElementByCssSelector(".js-submit-btn").click();//点击发布
            Thread.sleep(2000);
            driver.quit();//退出  ChromeDriver

        }catch (Exception e){
            throw new Exception(e);
        }finally {
            if (driver != null)driver.quit();//退出  ChromeDriver
        }

    }

    private void getWangyiPcUrl(WebDriver driver,String url) throws Exception{
        //https://www.163.com/news/article/H9O7LQC8000189FH.html
        //https://www.163.com/dy/article/H9OAROJK05529X0L.html
        //https://www.163.com/ent/article/H9QB0PL400038FO9.html
        //https://www.163.com/tech/article/H5F92G6N00097U7R.html
        //https://www.163.com/sports/article/H9Q9E6KS00058781.html
        url = url.substring(0,url.indexOf(".html")+5);
        String urlName = url.substring(url.lastIndexOf("/")+1,url.length());

        ArrayList<String> list = new ArrayList<>();
        list.add("https://www.163.com/news/article/"+ urlName);
        list.add("https://www.163.com/dy/article/"+ urlName);
        list.add("https://www.163.com/ent/article/"+ urlName);
        list.add("https://www.163.com/tech/article/"+ urlName);
        list.add("https://www.163.com/sports/article/"+ urlName);
        for (String pcUrl : list){
            try {
                driver.get(pcUrl);
                Thread.sleep(2000);
                ((RemoteWebDriver)driver).findElementByCssSelector(".post_title");//获取标题元素，如果不存在会报异常
                return;//上一步能正常运行说明，driver正常打开页面，可以直接返回driver
            }catch (Exception e){

            }
        }
    }

    @Test
    public void tengXunNewsTest() throws Exception {

        String url = "https://new.qq.com/rain/a/20220608A01CQD00";
        String accessToken = "{\"qq_access_token\":\"79_3ZbKnqWZcKqXEeRpR6zfYJAylPkuqo94jhQNaxtQI-wkjzgrxvAjruynlEIJG6cs3OqHN7DO-Af_xE4EmFrpIQf5NCn00H-xoPtI2aLNHmQ\",\"qq_openid\":\"o_lAF55iqyk8Q3WCBY0oTjnL2Dxo\",\"qq_client_id\":\"101487368\"}";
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

            Thread.sleep(2000);
            String id= url.substring(url.lastIndexOf("/")+1,url.length());//20220608A01CQD00.html
            if (id.indexOf("V") == 8){//视频稿
                ((JavascriptExecutor) driver).executeScript("window.scrollTo(0,document.getElementById(\"Comment\").scrollHeight+300)");
            }else{
                ((JavascriptExecutor) driver).executeScript("window.scrollTo(0,document.body.scrollHeight)");
            }
            Thread.sleep(1000);
            String handle = driver.getWindowHandle();
            driver = ((RemoteWebDriver)driver).switchTo().frame("commentIframe");

            ((RemoteWebDriver)driver).findElementById("J_Textarea").sendKeys(comment);//输入评论
            ((RemoteWebDriver)driver).findElementById("J_PostBtn").click();//点击评论
            Thread.sleep(2000);
            //获取评论截屏，并把图片保存到服务器，关联当前任务处理反馈表
            fileDir = fileDir.endsWith("/") ? fileDir : fileDir + File.separator;
            String fileExt = ".png";
            String fileName = FileUtils.getFileName(fileExt);
            String filePath = "taskback/" + DateUtil.format(new Date(),"yyyy/MM/dd/");
            String pfileDir = FileUtils.getFileDir(fileDir, filePath+"/"+fileName);

            ((RemoteWebDriver)driver).findElementByCssSelector(".J_userCenter").click();//打开我的评论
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

    @Test
    public void thepaperNewsTest() throws Exception {

        String url = "https://news.cctv.com/2024/04/09/ARTIAhhBstsMg6wPazmyRRTG240409.shtml";
        String accessToken = "";
        String comment = "非常好，点赞啦啦。。。。。。。。。。。。。。。。。。";
        String fileDir = "C:\\mnt\\application\\file";
        //如果是app端链接，需要转换成pc端链接
        if (url.startsWith("https://m.thepaper.cn/")){
            url = url.replaceAll("https://m.thepaper.cn","https://www.thepaper.cn");
        }


        WebDriver driver;
        driver = SeleniumUtils.getWebDriver("http://192.168.11.140:32769/wd/hub");
        driver.manage().window().maximize();

        driver.get(url);

        JSONObject jsonObject = JSONObject.parseObject(accessToken);

        Iterator iter = jsonObject.entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry entry = (Map.Entry) iter.next();
            Cookie cookie = new Cookie(entry.getKey().toString(),entry.getValue().toString(),".thepaper.cn","/",new Date(9999,12,30));
            driver.manage().addCookie(cookie);
        }

        Thread.sleep(3000);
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
            ((RemoteWebDriver)driver).findElementById("commText").sendKeys(comment);
            ((RemoteWebDriver)driver).findElementByCssSelector(".aqw_pub").click();//点击发布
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
