package com.yirong.review.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yirong.csp.common.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * KOL信息表
 *
 * @author songchuanfu
 * @since 2024年4月26日16:41:43
 */
@Data
@TableName("biz_kol_info")
@ApiModel(value = "BizKolInfo", description = "KOL信息实体类")
public class KolInfo extends BaseEntity implements Serializable {

    /**
     * 姓名
     */
    @ApiModelProperty(value = "姓名", required = true)
    private String name;

    /**
     * 性别
     */
    @ApiModelProperty(value = "性别", allowableValues = "男,女,其他")
    private String gender;

    /**
     * 年龄
     */
    @ApiModelProperty(value = "年龄", example = "30")
    private Integer age;

    /**
     * 职业
     */
    @ApiModelProperty(value = "职业", example = "演员")
    private String occupation;

    /**
     * 联系方式
     */
    @ApiModelProperty(value = "联系方式", example = "13800138000")
    private String contact;

    /**
     * 社交媒体账号
     */
    @ApiModelProperty(value = "社交媒体账号", example = "@BizKolInfo")
    private String socialMedia;

    /**
     * 是否在白名单中
     */
    @ApiModelProperty(value = "是否在白名单中", example = "true")
    private Integer whiteList;

    /**
     * 表现评级
     */
    @ApiModelProperty(value = "表现评级", example = "5")
    private Integer rating;

    @ApiModelProperty("创建人")
    private String createBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("更新人")
    private String updateBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("更新时间")
    private Date updateTime;

}
