package com.yirong.review.config;


import com.yirong.csp.common.config.DefaultWebMvcConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;

import javax.annotation.PostConstruct;

@Configuration
@Slf4j
public class ReviewMvcConfig extends DefaultWebMvcConfig {

    @PostConstruct
    public void afterIint() {
        log.info("auth server mvc config init ");
    }


    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        //registry.addRedirectViewController("login", "/static/login2.html");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry r) {
        log.info("设置静态资源配置");
//        r.addResourceHandler("/**").addResourceLocations("classpath:/static/");
//        r.addResourceHandler("/assets/**").addResourceLocations("classpath:/static/assets/");
//        r.addResourceHandler("/components/**").addResourceLocations("classpath:/static/components/");
//        r.addResourceHandler("/json/**").addResourceLocations("classpath:/static/json/");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
    }

    public void addCorsMappings(CorsRegistry registry) {
        //registry.addMapping("/**").allowedOrigins(new String[]{"*"}).allowCredentials(true).allowedMethods(new String[]{"GET", "POST", "DELETE", "PUT"}).maxAge(86400L);
    }

}
