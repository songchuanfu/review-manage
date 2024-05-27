package com.yirong.review.entity;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yirong.csp.common.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 网评制作任务
 */
@Data
@TableName("rm_make_manage")
@ApiModel(value = "rm_make_manage",description = "网评制作任务")
public class MakeManage extends BaseEntity {

    @ApiModelProperty(value = "标题")
    private String title;

    @JsonFormat(pattern="yyyy-MM-dd",timezone = "GMT+8")
    @ApiModelProperty(value = "期限开始时间")
    private Date beginTime;

    @JsonFormat(pattern="yyyy-MM-dd",timezone = "GMT+8")
    @ApiModelProperty(value = "期限结束时间")
    private Date endTime;

    @ApiModelProperty(value = "任务说明")
    private String remark;

    @ApiModelProperty(value = "创建人id")
    private String createBy;

    @ApiModelProperty(value = "创建人名称")
    private String createName;

    @ApiModelProperty(value = "创建人电话")
    private String phone;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createTime;

    @ApiModelProperty(value = "更新人id")
    private String updateBy;

    @ApiModelProperty(value = "更新时间")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date updateTime;

    @ApiModelProperty(value = "网省编号")
    private String province;

    @ApiModelProperty(value = "地市编号")
    private String city;

    @ApiModelProperty(value = "区县编号")
    private String country;

    @ApiModelProperty(value = "单位编号")
    private String unitId;

    @ApiModelProperty(value = "单位编号")
    private String unitName;

    @ApiModelProperty(value = "单位名称")
    private String deptId;

    @ApiModelProperty(value = "部门名称")
    private String deptName;

    @ApiModelProperty(value = "审核状态0待审核 1审核通过 2审核不通过")
    private String auditStatus;
    @ApiModelProperty(value = "审核人id")
    private String auditBy;
    @ApiModelProperty(value = "审核时间")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date auditTime;

    @ApiModelProperty(value = "网评任务类型0稿件 1宣传")
    private String taskType;

    @ApiModelProperty(value = "发布状态0草稿 1已发布 2撤销")
    private String publishStatus;
    @ApiModelProperty(value = "执行状态0未完成 1执行中 2完成")
    private String executeStatus;
	@ApiModelProperty(value = "删除标识0正常 1删除")
    private String delFlag;

	@ApiModelProperty(value = "上报要求编号(0:成功发布后上报 1:上传链接 2:上传截图)")
    private String reportRequireCode;
	@ApiModelProperty(value = "上报要求名称(0:成功发布后上报 1:上传链接 2:上传截图)")
    private String reportRequireName;

    @ApiModelProperty(value = "执行反馈预期总数")
    private Integer excuteBackCount;
    @ApiModelProperty(value = "角色code，逗号分隔")
    private String roleCode;
    private String roleName;
    @ApiModelProperty(value = "组织类型 0按单位 1按角色类型")
    private String organizeType;
    @ApiModelProperty(value = "发布人id")
    private String publishorId;
    @ApiModelProperty(value = "发布人名字")
    private String publishorName;
    @ApiModelProperty(value = "发布时间")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date publishTime;

	@TableField(exist = false)
    @ApiModelProperty(value = "执行人名称(英文逗号隔开)")
    private String executorName;

    /**
     * 删除文件id
     */
    @TableField(exist = false)
    private List<String> removeFiles;

    /** 上传文件信息 */
    @TableField(exist = false)
    private List<TaskFile> taskFiles;
    @TableField(exist = false)
    private List<String> uploadType;
    /** 执行范围 */
    @TableField(exist = false)
    private List<MakeExecute> makeExecutes;

    @ApiModelProperty(value = "执行状态0未完成 1完成")
    @TableField(exist = false)
    private String backStatus;

    @ApiModelProperty(value = "是否手动评分 0否 1是")
    @TableField(exist = false)
    private String scoreFlag;

    @ApiModelProperty(value = "执行单位名称")
    @TableField(exist = false)
    private String backUnitName;

    @ApiModelProperty(value = "执行人")
    @TableField(exist = false)
    private String backUserName;

    @ApiModelProperty(value = "执行人Id")
    @TableField(exist = false)
    private String userId;

    @ApiModelProperty(value = "执行任务链接")
    @TableField(exist = false)
    private String taskUrl;

    @ApiModelProperty(value = "评分")
    @TableField(exist = false)
    private Integer score;

    @TableField(exist = false)
    private String backId;

    @TableField(exist = false)
    @ApiModelProperty(value = "发布id")
    private String publishId;
    
}
