package com.yirong.review.entity;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yirong.csp.common.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import java.util.Date;

/**
 * 敏感词实体类
 *
 * @author songchuanfu
 * @date 2024/04/19 16:26
 **/
@TableName("biz_sensitive_word")
@ApiModel(value = "SensitiveWord对象", description = "SensitiveWord对象")
@Data
public class SensitiveWord extends BaseEntity {

    @Excel(name = "敏感词名称", width = 15.0)
    @ApiModelProperty("敏感词名称")
    @NotEmpty(message = "敏感词名称不能为空")
    @Length(max = 100, message = "标题名称长度不能超过100")
    private String sensitiveWordName;

    @Excel(name = "敏感词类型", width = 15.0)
    @ApiModelProperty("敏感词类型")
    private Integer sensitiveWordType;

    @Excel(name = "敏感词描述", width = 30.0)
    @ApiModelProperty("敏感词描述")
    @Length(max = 400, message = "敏感词描述长度不能超过400")
    private String sensitiveWordDescribe;

    @ApiModelProperty("启用状态：TRUE-启用，FALSE-禁用")
    private String enableStatus;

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
