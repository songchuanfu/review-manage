package com.yirong.review;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.ApplicationPidFileWriter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
@ComponentScan(basePackages = {"com.yirong.csp.generator","com.yirong.csp","com.yirong.review","com.yirong.csp.starter.redis",
        "com.yirong.csp.common","com.yirong.csp.admin","com.yirong.csp.auth"})//"com.sgcc.isc"
@MapperScan({"com.yirong.csp.file.mapper","com.yirong.**.dao*"})
@EnableConfigurationProperties(com.yirong.review.properties.FileServerProperties.class)
public class ReviewAdminApplication { //extends SpringBootServletInitializer

//    @Override
//    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
//        return builder.sources(ReviewAdminApplication.class);
//    }

    public static void main(String[] args) {
        //解决netty冲突
        System.setProperty("es.set.netty.runtime.available.processors", "false");
        SpringApplication app = new SpringApplication(ReviewAdminApplication.class);
        app.addListeners(new ApplicationPidFileWriter());
        app.run(args);
    }

    @Bean(name="restTemplatea")
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }


}
