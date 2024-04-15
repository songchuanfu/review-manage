package com.yirong.review.config;

import com.yirong.csp.auth.server.config.SecurityConfig;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

/**
 * 文件名：DemoWebSecurityConfig.java
 * 说明：配置WebSecurity
 * 作者：陈江海
 * 创建时间：2019-09-17
 * 版权所有：福建亿榕信息技术有限公司
 */
@Configuration
@EnableWebSecurity
@Order(4)
public class ReviewSecurityConfig extends SecurityConfig {

    @Override
    public void configure(WebSecurity web) throws Exception {
        super.configure(web);
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.authorizeRequests().antMatchers("/oauth/**").permitAll()
                .and().authorizeRequests().antMatchers("/auth/**").permitAll()
                .antMatchers(securityProperties.getAuth().getHttpUrls()).authenticated()
                .antMatchers(securityProperties.getIgnore().getUrls()).permitAll()
                .and().authorizeRequests().anyRequest().authenticated()
                .and()
                .apply(validateCodeSecurityConfig)
                .and()
                .apply(openIdAuthenticationSecurityConfig)
                .and()
                .apply(mobileAuthenticationSecurityConfig)
                .and()
                .apply(userNamePwdAuthenticationSecurityConfig)
                .and()
                .apply(iscAuthenticationSecurityConfig)
                .and()
                .apply(clientIdAuthenticationSecurityConfig)
                .and()
                .csrf().disable()
                // 解决不允许显示在iframe的问题
                .headers().frameOptions().disable().cacheControl();
    }
}
