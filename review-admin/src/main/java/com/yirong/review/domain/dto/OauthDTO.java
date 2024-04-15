package com.yirong.review.domain.dto;

import lombok.Data;

/**
 *@description: 认证的接收参数实体
 *@author:gaorenyao
 *@createTime:2021/8/23 8:41
 *@version:1.0
 */
@Data
public class OauthDTO {

    /**
     * 接收时token不为空则是手动回调直接回调token
     */
    private String access_token;

    /**
     * uid为微博授权用户的UID
     */
    private String uid;

    /**
     * token的过期时间
     */
    private long expires_in;

    /**
     * 手动回调的token
     */
    private String code;

    /**
     * 账号的id
     */
    private String accountId;

    /**
     * 账号的类型，默认渠道编码
     */
    private String oauthType;

    /**
     * 应用唯一标识对应的密钥
     */
    private String clientSecret;

    /**
     * 应用唯一标识
     */
    private String clientId;

    /**
     * 账号类型，该渠道所属的账号类型0无需回调1自动回调2手动回调
     */
    private Integer accountType;

    /**
     * 回调的数据
     */
    private String oauthResult;

    /**
     *接收logid
     */
    private String oauthLogId;

}
