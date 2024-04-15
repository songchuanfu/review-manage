package com.yirong.review.config;


import com.yirong.csp.common.config.DefauInterceptorConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import javax.annotation.PostConstruct;

@Configuration
@Slf4j
public class ReviewInterceptorConfig extends DefauInterceptorConfig {
    @Value("${review.file.dir}")
    private String locationpath;

    @PostConstruct
    public void afterIint() {
        log.info("demo  Interceptor config init ");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry r) {
        log.info("设置静态资源配置");
//        r.addResourceHandler("/**").addResourceLocations("classpath:/static/");
//        r.addResourceHandler("/assets/**").addResourceLocations("classpath:/static/assets/");
//        r.addResourceHandler("/components/**").addResourceLocations("classpath:/static/components/");
//        r.addResourceHandler("/json/**").addResourceLocations("classpath:/static/json/");
        r.addResourceHandler("/**/file/**").addResourceLocations("file:"+locationpath);
        //r.addResourceHandler("/**/upload/**").addResourceLocations("file:"+locationpath);
    }

 

}
