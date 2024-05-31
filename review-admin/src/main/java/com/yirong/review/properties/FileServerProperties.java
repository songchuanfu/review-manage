package com.yirong.review.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;

import java.util.List;

@Setter
@Getter
@ConfigurationProperties(prefix = "review")
@RefreshScope
public class FileServerProperties {
    /**
     * 为以下3个值，指定不同的自动化配置
     * aliyun：阿里云oss
     * fastdfs：本地部署的fastDFS
     * disk:本地硬盘存储
     */
    private String type;

    //远程图片抓取url白名单

    /*private OssProperties oss = new OssProperties();


    private FileProperties disk = new FileProperties();*/
}
