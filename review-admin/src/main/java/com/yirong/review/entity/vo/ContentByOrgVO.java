package com.yirong.review.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 * @author songchuanfu
 * @Date 2024-05-18 10:46
 */

@Data
@ApiModel(value = "ContentByOrgVO", description = "文章统计-按组织文章发布数量排名统计")
public class ContentByOrgVO {
	
	@ApiModelProperty(value = "组织名称")
	private String orgName;
	
	@ApiModelProperty(value = "文章发布总数")
	private String contentPushTotal;
	
	@ApiModelProperty(value = "用户名称")
	private String userName;
	
	@ApiModelProperty(value = "文章创建时间")
	private String createTime;
}
