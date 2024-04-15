package com.yirong.review.es.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * ES搜索查询条件封装类
 *
 * @author chenyf
 * @since 2019-12-10
 * @Company 福建亿榕信息技术有限公司
 */
@Getter
@Setter
@ApiModel(value = "EsRequestModel", description = "ES搜索查询条件")
public class EsRequestModel extends BaseModel {

    private static final long serialVersionUID = 4808393593520200639L;

    /**
     * 标题
     */
    private String title;

    /**
     * taskId
     */
    @ApiModelProperty(value = "任务发布Id", dataType = "String")
    private String taskId;

    private String userId;

    /**
     * 反馈表状态
     */
    private String backStatus;

    /**
     * 查询index
     */
    private String indexAlias;

    /**
     * 查询createTime字段 如：前端工作台查询本周办理
     */
    private String beginTimestr;
    private String endTimestr;

    /**
     * 查询endTime字段 如：前端工作台查询当前进行中
     */
    private String gtEndTime;

    private String delFlag;

    private String demandName;

}
