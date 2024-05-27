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
@ApiModel(value = "ContentByOrgVO", description = "文章统计-按区域统计")
public class ContentOrderVO {
	
	@ApiModelProperty(value = "区域名称")
	private String channelName;
	
	@ApiModelProperty(value = "文章标题")
	private String contentTitle;

	@ApiModelProperty(value = "文章浏览量")
	private String views;

	@ApiModelProperty(value = "创建时间")
	private String createTime;
}
