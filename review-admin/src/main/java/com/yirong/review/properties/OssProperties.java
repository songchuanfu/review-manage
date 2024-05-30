package com.yirong.review.properties;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class OssProperties {
    private String accessKeyId;
    private String accessKeySecret;
    private String endpoint;
    private String bucketName;
    private Boolean nginxProxy;
    private String proxyPass;

}
