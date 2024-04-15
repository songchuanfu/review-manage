package com.yirong.review.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yirong.csp.common.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@ApiModel(value = "rm_task_back_file",description = "任务执行反馈文件表")
@Data
@TableName("rm_task_back_file")
public class TaskBackFile extends BaseEntity {

    @ApiModelProperty(value = "rm_task_execute_back主键")
    private String backId;
    @ApiModelProperty(value = "文件路径")
    private String filePath;
    @ApiModelProperty(value = "文件类型")
    private String fileType;
    @ApiModelProperty(value = "文件名称")
    private String fileName;
    @ApiModelProperty(value = "文件大小")
    private long fileSize;
    @ApiModelProperty(value = "文件分组")
    private String groupType;
    @ApiModelProperty(value = "创建人id")
    private String createBy;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createTime;

    @ApiModelProperty(value = "更新人id")
    private String updateBy;

    @ApiModelProperty(value = "更新时间")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date updateTime;
    @ApiModelProperty(value = "原始文件名称")
    private String origName;
    @ApiModelProperty(value = "文件后缀")
    private String fileExt;
    @ApiModelProperty(value = "静态资源路径")
    private String uploadUrl;
    @ApiModelProperty(value = "文件来源 0上传 1自动评论截屏")
    private String fileSource;

    /**
     * 文件HTTP地址
     */
    @TableField(exist = false)
    private String url;
    /**
     * 1、视频文件封面HTTP地址
     * 2、图片缩略图HTTP地址
     * 3、其他文件封面HTTP地址
     */
    @TableField(exist = false)
    private String thumbnailUrl;

    @TableField(exist = false)
    private String excuteBackTable;

    @TableField(exist = false)
    private String createTimestr;
    @TableField(exist = false)
    private String updateTimestr;
}
