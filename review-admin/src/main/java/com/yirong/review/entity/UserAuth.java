package com.yirong.review.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yirong.csp.common.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * app端用户认证实体类
 *
 * @author songchuanfu
 * @date 2024/04/19 16:26
 **/
@TableName("biz_user_auth")
@ApiModel(value = "UserAuth对象", description = "UserAuth对象")
@Data
public class UserAuth extends BaseEntity {

    @TableId(
            value = "id",
            type = IdType.UUID
    )
    private String id;

    @ApiModelProperty("用户id")
    private String userId;

    /** 认证状态：1-启用，0-禁用 */
    @ApiModelProperty("认证启用状态：1-已认证启用，0-未认证 ")
    private String authStatus;

    @ApiModelProperty("用户中文名称")
    private String fullName;

    @ApiModelProperty("身份证号")
    private String idcardNo;

    @ApiModelProperty("创建人")
    private String createBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("更新人")
    private String updateBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("更新时间")
    private Date updateTime;

}
