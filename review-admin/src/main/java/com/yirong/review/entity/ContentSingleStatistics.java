package com.yirong.review.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yirong.csp.common.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Data
@TableName("biz_content_single_statistics")
@ApiModel(value = "biz_content_single_statistics", description = "单篇内容-内容数据统计表")
public class ContentSingleStatistics extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "内容id", example = "1234567890abcdef")
    @NotNull(message="内容id不能为空")
    private String contentId;

    @ApiModelProperty(value = "用户id")
    private String userId;

    @ApiModelProperty(value = "用户名")
    @TableField(exist = false)
    private String userName;

    @ApiModelProperty(value = "内容标题", example = "这是一篇示例文章")
    private String contentTitle;

    @ApiModelProperty(value = "发布时间", example = "2023-07-19 10:00:00")
    private Date publishTime;

    @ApiModelProperty(value = "浏览量", example = "100")
    private Integer views;

    @ApiModelProperty(value = "访客数", example = "50")
    private Integer visitors;

    @ApiModelProperty(value = "点赞数", example = "20")
    private Integer likes;

    @ApiModelProperty(value = "评论数", example = "10")
    private Integer comments;

    @ApiModelProperty(value = "分享次数", example = "10")
    private Integer shares;

    @ApiModelProperty(value = "转发次数", example = "10")
    private Integer pushCount;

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
