package com.yirong.review.util;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.springframework.beans.factory.annotation.Value;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;

/**
 * @author hyw
 * @company 亿榕
 * @since 2022/3/21 17:22
 */
@Slf4j
public class SeleniumUtils {

    private static volatile WebDriver instance = null;

    /**
     * 单例获取浏览器 driver
     * @param browserDriverType
     * @param browserDriverPath
     * @return
     * @throws Exception
     */
    public static WebDriver getWebDriver(String browserDriverPath, DesiredCapabilities browserDriverType) throws Exception {
        synchronized (WebDriver.class) {
            if (browserDriverPath.contains("http")) {
                //远程调用
                DesiredCapabilities chrome = DesiredCapabilities.chrome();
                chrome.setCapability(ChromeOptions.CAPABILITY, browserDriverType);
                instance = new RemoteWebDriver(new URL(browserDriverPath), chrome);
            } else {
                //本地调用
                System.setProperty("webdriver.chrome.driver", browserDriverPath);
                instance = new ChromeDriver(browserDriverType);
            }
            return instance;
        }
    }

    /**
     * 退出
     * @throws Exception
     */
    public static void driverQiut() {
        synchronized (WebDriver.class) {
            if (instance != null) {
                instance.quit();
                instance = null;
            }
        }
    }

    /**
     * 获取网页内容
     * @param driver    浏览器driver
     * @param url       需要访问的地址
     * @param sleepTime 等待浏览器跳转时间
     * @return
     */
    public static Document getUrlDocument(WebDriver driver, String url, long sleepTime) throws Exception {
        driver.get(url);
        Thread.sleep(sleepTime);
        Document parse = Jsoup.parse(driver.getPageSource());
        return parse;
    }


    public static WebDriver getWebDriver(String driverPath) throws Exception {

        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
//        String userAgent = node.getStringJsonValue(USER_AGENT);
        //设置User-Agent
//        if (StringUtils.isNotBlank(userAgent)) {
//            options.addArguments("user-agent=\"" + userAgent + "\"");
//        }
        //禁用JS
//        if ("1".equals(node.getStringJsonValue(JAVASCRIPT_DISABLED))) {
//        options.addArguments("–-disable-javascript");
//        }
        //禁用加载图片
//        if ("1".equals(node.getStringJsonValue(IMAGE_DISABLED))) {
        HashMap<String, Object> prefs = new HashMap<>();
        prefs.put("profile.default_content_settings", 2);
        options.setExperimentalOption("prefs", prefs);
        options.addArguments("blink-settings=imagesEnabled=false");
//        }
        //隐藏滚动条
//        if ("1".equals(node.getStringJsonValue(HIDE_SCROLLBAR))) {
//        options.addArguments("--hide-scrollbars");
//        }

        options.addArguments("--disable-gpu");//禁止gpu渲染
        //无头模式
//        if ("1".equals(node.getStringJsonValue(HEADLESS))) {
//            options.setHeadless(true);
//              options.addArguments("--headless");
//        }
        //禁用沙盒模式
//        if (!"1".equals(node.getStringJsonValue(SANDBOX))) {
//        options.addArguments("--no-sandbox");
//        }
        //隐身模式
//        if ("1".equals(node.getStringJsonValue(INCOGNITO))) {
//            options.addArguments("--incognito");
//        }
        //禁用插件
//        if ("1".equals(node.getStringJsonValue(PLUGIN_DISABLE))) {
        options.addArguments("--disable-plugins");
//        }
        //禁用Java
//        if ("1".equals(node.getStringJsonValue(JAVA_DISABLE))) {
        options.addArguments("--disable-java");
//        }
        //设置窗口大小
//        String windowSize = node.getStringJsonValue(WINDOW_SIZE);
//        if (StringUtils.isNotBlank(windowSize)) {
//            options.addArguments("--window-size=" + windowSize);
//        }
        //最大化
//        if ("1".equals(node.getStringJsonValue(MAXIMIZED))) {
//        options.addArguments("--start-maximized");
//        }
        //设置其他参数
//        String arguments = node.getStringJsonValue(ARGUMENTS);
//        if (StringUtils.isNotBlank(arguments)) {
//            options.addArguments(Arrays.asList(arguments.split("\r\n")));
//        }
        //设置代理
//        if (StringUtils.isNotBlank(proxyStr)) {
//            Proxy proxy = new Proxy();
//            proxy.setHttpProxy(proxyStr);
//            options.setProxy(proxy);
//        }
        WebDriver driver = null;
        if (driverPath.contains("http")) {
            //远程调用
            DesiredCapabilities chrome = DesiredCapabilities.chrome();
            chrome.setCapability(ChromeOptions.CAPABILITY, options);
            driver = new RemoteWebDriver(new URL(driverPath), chrome);
        } else {
            //本地调用
            System.setProperty("webdriver.chrome.driver", driverPath);
            driver = new ChromeDriver(options);
        }
        return driver;
    }
}
