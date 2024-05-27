package com.yirong.review.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yirong.csp.common.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@TableName("biz_content")
@ApiModel(value = "文章管理biz_content", description = "内容主体表")
public class BizContent extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "内容头像url")
    private String headImag;

    @ApiModelProperty(value = "栏目ID")
    private String channelId;

    @ApiModelProperty(value = "栏目名称")
    @TableField(exist = false)
    private String channelName;

    @ApiModelProperty(value = "发布组织id")
    private String orgId;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "发布时间")
    private Date publishTime;

    @ApiModelProperty(value = "发布管理员")
    private String publishUserId;

    @ApiModelProperty(value = "内容标题", required = true)
    private String title;

    @ApiModelProperty(value = "简短标题")
    private String shortTitle;

    @ApiModelProperty(value = "内容")
    private String content;

    @ApiModelProperty(value = "内容密级")
    private Long secretId;

    @ApiModelProperty(value = "内容状态(0-待审核 1=已审核)")
    private Integer status;

    @ApiModelProperty(value = "创建方式（1:直接创建 2:推送）")
    private Integer bornType;

    @ApiModelProperty(value = "排序值")
    private Long sortNum;

    @ApiModelProperty(value = "是否置顶")
    private Integer topStatus;

    @ApiModelProperty(value = "置顶时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date topTime;

    @ApiModelProperty(value = "内容来源id")
    private String contentSourceName;

    @ApiModelProperty(value = "作者")
    private String author;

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

    /** 上传文件信息 */
    @TableField(exist = false)
    private List<BizContentFile> BizContentFile;
    @TableField(exist = false)
    private List<String> uploadType;
    /**
     * 删除文件id
     */
    @TableField(exist = false)
    private List<String> removeFiles;
}
