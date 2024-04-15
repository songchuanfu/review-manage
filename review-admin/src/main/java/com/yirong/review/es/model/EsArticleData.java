
package com.yirong.review.es.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import java.util.List;

/**
 * ES搜索结果
 *
 * @author cyf
 */
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class EsArticleData extends EsBaseData {

    private static final long serialVersionUID = 2615655448749049434L;

    /**
     * 任务执行反馈表id
     */
    private String id;

    /**
     * 任务发布表id
     */
    private String taskId;

    /**
     * 任务执行范围表id
     */
    private String executeId;
    /**
     * 执行人id
     */
    private String userId;
    /**
     * 执行人名称
     */
    private String userName;
    /**
     * 执行人单位id
     */
    private String unitId;
    /**
     * 执行人单位名称
     */
    private String unitName;
    /**
     * 执行人部门id
     */
    private String deptId;
     /**
     * 执行人部门名称
     */
    private String deptName;
     /**
     * 执行人所属省公司
     */
    private String province;
     /**
     * 执行人所属市公司
     */
    private String city;
     /**
     * 执行人所属县公司
     */
    private String country;
     /**
     * 执行人评论
     */
    private String commentTxt;
     /**
     * 执行人id
     */
    private String createBy;
     /**
     * 执行时间
     */
    private String createTime;
     /**
     * 更新人
     */
    private String updateBy;
     /**
     * 更新时间
     */
    private String updateTime;
     /**
     * 执行状态0未完成 1完成
     */
    private String backStatus;

     /**
     * 执行反馈-文件路径
     */
    private String filePath;
     /**
     * 执行反馈-文件类型
     */
    private String fileType;
     /**
     * 执行反馈-文件名称
     */
    private String fileName;
     /**
     * 执行反馈-文件大小
     */
    private String fileSize;
     /**
     * 执行反馈-文件分组
     */
    private String groupType;
     /**
     * 执行反馈-原始文件名称
     */
    private String origName;
     /**
     * 执行反馈-文件后缀
     */
    private String fileExt;
     /**
     * 执行反馈-静态资源路径
     */
    private String uploadUrl;


     /**
     * 任务标题
     */
    private String title;
     /**
     * 任务链接
     */
    private String taskUrl;
     /**
     * 期限开始时间
     */
    private String beginTime;
     /**
     * 期限结束时间
     */
    private String endTime;
     /**
     * 完成方式0手动 1自动
     */
    private String doneMethod;
     /**
     * 任务说明
     */
    private String remark;
     /**
     * 发布状态0草稿 1已发布 2撤销
     */
    private String publishStatus;
     /**
     * 执行状态0执行中 1完成
     */
    private String executeStatus;
     /**
     * 删除标识0正常 1删除
     */
    private String delFlag;
     /**
     * 执行反馈表名
     */
    private String excuteBackTable;
     /**
     * 分享渠道编号(英文逗号隔开字典task_chanel)
     */
    private String shareChannelCode;
    /**
     * 分享渠道名称(英文逗号隔开字典task_chanel)
     */
    private String shareChannelName;
     /**
     * 任务要求编号(英文逗号隔开字典task_demand)
     */
    private String demandCode;
     /**
     * 任务要求名称(英文逗号隔开字典task_demand)
     */
    private String demandName;
     /**
     * 执行反馈预期总数
     */
    private Integer excuteBackCount;

    /**
     * 角色code，逗号分隔
     */
    private String roleCode;
    private String roleName;
    @ApiModelProperty(value = "发布人id")
    private String publishorId;
    @ApiModelProperty(value = "发布人名字")
    private String publishorName;
    @ApiModelProperty(value = "发布时间")
    private String publishTime;

    @ApiModelProperty(value = "评分")
    private Integer score;
    @ApiModelProperty(value = "是否手动评分 0否 1是")
    private String scoreFlag;
    @ApiModelProperty(value = "反馈说明")
    private String backRemark;
    @Override
    public void setShowProperties() {
        //可设置数据转化，用于前端展现

    }
}
