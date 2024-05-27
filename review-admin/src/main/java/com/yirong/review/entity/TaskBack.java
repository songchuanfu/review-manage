package com.yirong.review.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yirong.csp.common.entity.BaseEntity;
import com.yirong.csp.common.entity.User;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@ApiModel(value = "rm_task_execute_back", description = "任务执行反馈表")
@Data
@TableName("rm_task_execute_back")
public class TaskBack extends BaseEntity {
    @ApiModelProperty(value = "rm_task_manage主键")
    private String taskId;
    @ApiModelProperty(value = "rm_task_execute主键")
    private String executeId;
    @ApiModelProperty(value = "执行人id")
    private String userId;
    @ApiModelProperty(value = "执行人id")
    private String userName;

    @ApiModelProperty(value = "评论")
    private String commentTxt;
    @ApiModelProperty(value = "执行状态0未完成 1完成")
    private String backStatus;

    @ApiModelProperty(value = "评分")
    private Integer score;
    @ApiModelProperty(value = "是否手动评分 0否 1是")
    private String scoreFlag;

    @ApiModelProperty(value = "执行人")
    private String createBy;

    @ApiModelProperty(value = "执行时间")
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createTime;

    @ApiModelProperty(value = "更新人(评分人)")
    private String updateBy;

    @ApiModelProperty(value = "更新时间(评分时间)")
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

    @ApiModelProperty(value = "单位名称")
    private String unitName;

    @ApiModelProperty(value = "单位名称")
    private String deptId;

    @ApiModelProperty(value = "部门名称")
    private String deptName;

    @ApiModelProperty(value = "反馈说明")
    private String backRemark;

    /**
     * 删除文件id
     */
    @TableField(exist = false)
    private List<String> removeFiles;

    /** 上传文件信息 */
    @TableField(exist = false)
    private List<TaskBackFile> taskBackFiles;
    @TableField(exist = false)
    private List<String> uploadType;

    @TableField(exist = false)
    private String excuteBackTable;

    @TableField(exist = false)
    private String createTimestr;
    @TableField(exist = false)
    private String updateTimestr;
    //执行反馈单更新消息队列用
    @TableField(exist = false)
    private User user;

//===============================
    /**
     * 已完成数量
     */
    @TableField(exist = false)
    private Integer doneNum=0;
    /**
     * 未完成数量
     */
    @TableField(exist = false)
    private Integer todoNum=0;
    /**
     * 未定义数量
     */
    @TableField(exist = false)
    private Integer tmpNum;

    /**
     * 任务总量
     */
    @TableField(exist = false)
    private Integer taskNum;
//===============================

    @TableField(exist = false)
    private String title;
    
    @TableField(exist = false)
    private String demandName;
    
    @TableField(exist = false)
    private String taskUrl;
    
    @TableField(exist = false)
    private String shareChannelName;
    
    @TableField(exist = false)
    private String endTime;
    
    @TableField(exist = false)
    private String auditStatus;
    
    @TableField(exist = false)
    private String doneMethod;
    
    @TableField(exist = false)
    private String publishTime;

    @TableField(exist = false)
    private String publishorName;
    

}
