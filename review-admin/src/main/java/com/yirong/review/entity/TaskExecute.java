package com.yirong.review.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yirong.csp.common.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value = "rm_task_execute", description = "任务执行表")
@Data
@TableName("rm_task_execute")
public class TaskExecute extends BaseEntity {
    @ApiModelProperty(value = "rm_task_manage主键")
    private String taskId;
    @ApiModelProperty(value = "执行分组id(单位或角色或人员id)")
    private String groupId;
    @ApiModelProperty(value = "执行分组名称(单位或角色或人员)")
    private String groupName;
    @ApiModelProperty(value = "执行范围0人员 1单位 2角色")
    private String excuteType;
    @ApiModelProperty(value = "执行分组id全路径")
    private String groupAllId;
    @ApiModelProperty(value = "单位id")
    private String unitId;
    @ApiModelProperty(value = "单位名称")
    private String unitName;

}
