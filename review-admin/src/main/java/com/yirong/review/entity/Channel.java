package com.yirong.review.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yirong.csp.common.entity.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import java.util.List;

/**
 * 渠道栏目实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("rm_task_channel")
public class Channel extends BaseEntity<Channel> {

	private static final long serialVersionUID = -6724030439803514319L;

	/**
	 * 渠道名称
	 */
	private String channelName;
	/**
	 * 渠道编号
	 */
	private String channelCode;
	@ApiModelProperty("配置信息json")
	private String configInfo;
	@ApiModelProperty("排序")
	private Integer sort;
	@ApiModelProperty("是否需要认证：0、否，1、是")
	private String authType;
	@ApiModelProperty("启用0启用，1禁用")
	private String disableType;
	@ApiModelProperty("账号类型，该渠道所属的账号类型0无需回调1自动回调2手动回调")
	private String accountType;

	/**
	 * 删除状态
	 */
	private String delStatus;
	/**
	 * 创建人全名
	 */
	private String createName;
	/**
	 *创建时间
	 */
	private Date createTime;
	/**
	 *创建人id
	 */
	private String createBy;
	/**
	 * 更新人全名
	 */
	private String updateName;
	/**
	 *创建时间
	 */
	private Date updateTime;
	/**
	 *创建人id
	 */
	private String updateBy;

	/**
	 * 完整认证地址
	 */
    @TableField(exist = false)
	private String redirectUri;

}
