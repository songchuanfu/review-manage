package com.yirong.review.domain.parameter;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 *@description: 认证类的映射
 *@author:gaorenyao
 *@createTime:2021/8/23 10:02
 *@version:1.0
 */
@Component
@Data
@ConfigurationProperties(prefix = "medium.oauth-class")
public class OauthClassMapping {

    private Map<String,String> mapping;
 }
