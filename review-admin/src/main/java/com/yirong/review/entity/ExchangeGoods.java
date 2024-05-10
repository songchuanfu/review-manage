package com.yirong.review.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yirong.csp.common.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@TableName("biz_exchange_goods")
@Data
@ApiModel(value = "BizExchangeGoods", description = "兑换积分商品表")
public class ExchangeGoods extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "商品编号")
    private String goodsCode;

    @ApiModelProperty(value = "商品名称")
    private String goodsName;

    @ApiModelProperty(value = "图片名称")
    private String imgName;

    @ApiModelProperty(value = "图片路径")
    private String imgPath;

    @ApiModelProperty(value = "商品价格")
    private BigDecimal goodsPrice; // 使用BigDecimal代替double(10,2)以获得更精确的浮点数表示

    @ApiModelProperty(value = "商品兑换消耗积分")
    private Integer goodsJf;

    @ApiModelProperty(value = "商品库存数量")
    private Integer total;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "状态 0停用 1正常")
    private Integer status;

    /** 上传文件信息 */
    @TableField(exist = false)
    private List<ExchangeGoodsFile> exchangeGoodsFile;
    @TableField(exist = false)
    private List<String> uploadType;
    /**
     * 删除文件id
     */
    @TableField(exist = false)
    private List<String> removeFiles;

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
