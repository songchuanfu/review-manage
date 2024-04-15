package com.yirong.review.config;

import com.yirong.csp.auth.client.annotation.EnableTokenStore;
import com.yirong.csp.auth.client.config.DefaultResourceServerConf;
import com.yirong.csp.common.config.DefaultPasswordConfig;
import com.yirong.csp.common.properties.SecurityProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.ExpressionUrlAuthorizationConfigurer;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableResourceServer;

/**
 * 文件名：DemoResourceServerConfiguration.java
 * 说明：资源服务配置
 * 作者：陈江海
 * 创建时间：2019-09-17
 * 版权所有：福建亿榕信息技术有限公司
 */
@Configuration
@EnableResourceServer
@EnableConfigurationProperties(SecurityProperties.class)
@EnableTokenStore
@Import({DefaultPasswordConfig.class})
public class ReviewResourceServerConfiguration extends DefaultResourceServerConf {

    @Autowired
    private SecurityProperties securityProperties;

    /**
     * 配置哪些资源需要保护
     *
     * @param http
     * @throws Exception
     */
    @Override
    public void configure(HttpSecurity http) throws Exception {
        ExpressionUrlAuthorizationConfigurer<HttpSecurity>.AuthorizedUrl authorizedUrl = setHttp(http)
                .authorizeRequests()
                .antMatchers(securityProperties.getAuth().getHttpUrls()).authenticated()
                .antMatchers(securityProperties.getIgnore().getUrls()).permitAll()
                .antMatchers("/oauth/**").permitAll()
                .antMatchers("/auth/**").permitAll()
                .antMatchers(HttpMethod.OPTIONS).permitAll()
                .anyRequest();
        setAuthenticate(authorizedUrl);

        //允许使用iframe 嵌套，避免swagger-ui 不被加载的问题
        http.headers()
                .frameOptions()
                .disable()
                .and()
                .csrf().disable();
    }
}
