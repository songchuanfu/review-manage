package com.yirong.review.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yirong.csp.common.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import kotlin.jvm.Transient;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("biz_user_purchase_info")
@ApiModel(value = "biz_user_purchase_info", description = "用户积分兑换订单表")
public class BizUserPurchaseInfo extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("商品编号")
    private String goodsCode;

    @ApiModelProperty("商品价格（积分或金额）")
    private Integer goodsPrice;

    @ApiModelProperty("商品兑换消耗积分")
    private Integer goodsJf;

    @ApiModelProperty("订单数量")
    private Integer orderNum;

    @ApiModelProperty("用户账号")
    private String userAccount;

    @ApiModelProperty("用户id")
    private String userId;

    @ApiModelProperty("商品id")
    @NotNull(message = "商品id不能为空")
    private String goodsId;

    @ApiModelProperty("商品名称")
    private String goodsName;

    @ApiModelProperty("用户地址")
    private String userAddress;

    @ApiModelProperty("快递单号")
    private String courierNumber;

    @ApiModelProperty("快递公司")
    private String courierCompany;

    @ApiModelProperty("发货时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date shipDate;

    @ApiModelProperty("发货状态 0未发货 1已发货")
    private Integer shipStatus;

    @ApiModelProperty("收货时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date receiveDate;

    @ApiModelProperty("收货状态 0未收货 1已收货")
    private Integer receiveStatus;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("订单状态 0删除 1正常 2已取消")
    private Integer status;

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

    @ApiModelProperty("主图片路径")
    private String imgPath;

    @ApiModelProperty("用户地址id")
    @TableField(exist = false)
    private String userAddressId;
}
