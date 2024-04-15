package com.yirong.review;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.ApplicationPidFileWriter;

/**
 * @author grenyao
 * @Company 福建亿榕信息技术有限公司
 * @since 2021/1/9
 */

@SpringBootApplication
public class ReviewFrontApplication {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(ReviewFrontApplication.class);
        app.addListeners(new ApplicationPidFileWriter());
        app.run(args);
    }
}
