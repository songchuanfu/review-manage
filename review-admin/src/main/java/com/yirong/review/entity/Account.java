package com.yirong.review.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yirong.csp.common.entity.BaseEntity;
import lombok.Data;

import java.util.Date;

/**
 * 任务自动反馈账号表
 */
@Data
@TableName("rm_task_account")
public class Account extends BaseEntity {

    /**
     * 渠道名称
     */
    private String channelName;
    /**
     * 渠道编号
     */
    private String channelCode;
    /**
     * 账号昵称
     */
    private String accountNick;
    /**
     * 账号名
     */
    private String accountName;
    /**
     * 账号密码
     */
    private String accountPwd;
    /**
     * 账号类型，该渠道所属的账号类型0无需回调1自动回调2手动回调
     */
    private Integer accountType;

    private String accessToken;

    /**
     * token的过期时间
     */
    private long expiresIn;


    private long refreshExpiresIn;

    /**
     * refresh的过期赶时间
     */
    private String refreshToken;

    /**
     * 创建的时间，单位秒，用于判断token是否过期
     */
    private long tokenCreateTime;

    /**
     * 创建的时间，单位秒，用于判断refreshtoken是否过期
     */
    private long refreshTokenCreateTime;

    private String tokenUid;

    /**
     * 账号状态 0待审核，1审核中，2审核通过，3审核不通过
     */
    private String status;
    /**
     * 验证状态0:未认证 1:认证成功 2:认证失败 3:待认证
     */
    private String validStatus;
    /**
     * 有效时间
     */
    private Date effectiveTime;
    /**
     * 认证返回消息
     */
    private String message;
    /**
     * 删除状态
     */
    private String delStatus;
    /**
     * 网省id
     */
    private String province;
    private String provinceName;
    private String city;
    private String cityName;
    private String country;
    private String countryName;
    /**
     * 业务单位名称
     */
    private String unitName;

    /**
     * 业务单位ID
     */
    private String unitId;
    /**
     * 单位级别
     */
    private String unitLevel;
    private String deptId;
    private String deptName;

    private String remark;

    /**
     * 创建人全名
     */
    private String createName;
    /**
     *创建时间
     */
    private Date createTime;
    /**
     *创建人id
     */
    private String createBy;
    /**
     * 更新人全名
     */
    private String updateName;
    /**
     *创建时间
     */
    private Date updateTime;
    /**
     *创建人id
     */
    private String updateBy;
    /**
     *认证返回json串
     */
    private String oauthResult;



    /**
     * 账号名未脱敏
     */
    @TableField(exist = false)
    private String accountNameNoTM;
    /**
     * 账号密码未脱敏
     */
    @TableField(exist = false)
    private String accountPwdNoTM;


    /**
     * 腾讯openid
     */
    @TableField(exist = false)
    private String qq_openid;
    /**
     * 腾讯access_token
     */
    @TableField(exist = false)
    private String qq_access_token;


    /**
     * 百度贴吧stoken
     */
    @TableField(exist = false)
    private String stoken;
    /**
     * 百度贴吧bduss
     */
    @TableField(exist = false)
    private String bduss;

//    @TableField(exist = false)
//    private String clientId;
//    @TableField(exist = false)
//    private String redirectUrl;
//    /**
//     * 最新的定时时间
//     */
//    @TableField(exist = false)
//    private String lastTiming;
//
//    /**
//     * 显示前端的定时时间
//     */
//    @TableField(exist = false)
//    private String showTiming;
//
//
//    @TableField(exist = false)
//    private String encryptAccountPwd;

}
