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
import java.util.Date;
import java.util.List;

@TableName("biz_carousel_images")
@Data
@ApiModel(value = "CarouselImage", description = "轮播图信息实体类")
public class CarouselImage extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 图片地址 */
    @ApiModelProperty("图片地址")
    private String imageUrl;

    /** 标题 */
    @ApiModelProperty("标题")
    private String title;

    // 描述
    @ApiModelProperty("描述")
    private String description;

    /** 轮播图类型 */
    @ApiModelProperty("轮播图类型")
    private Integer carouselImagesType;

    /** 排序 */
    @ApiModelProperty("排序")
    private Integer orderIndex;

    /** 启用状态：1-启用，0-禁用 */
    @ApiModelProperty("启用状态：1-启用，0-禁用 ")
    private Integer enableStatus;

    /** 上传文件信息 */
    @TableField(exist = false)
    private List<CarouselImageFile> carouselImageFile;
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
