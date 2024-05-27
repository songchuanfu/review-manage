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
@ApiModel(value = "ContentTotal", description = "文章统计-总量")
public class ContentTotal {
	
	@ApiModelProperty(value = "浏览数")
	private Integer views;
	
	@ApiModelProperty(value = "访问量")
	private Integer visitors;

	@ApiModelProperty(value = "点赞数")
	private Integer likes;

	@ApiModelProperty(value = "评论数")
	private Integer comments;

	@ApiModelProperty(value = "分享数")
	private Integer shares;

	@ApiModelProperty(value = "转发数")
	private Integer pushCount;
}
