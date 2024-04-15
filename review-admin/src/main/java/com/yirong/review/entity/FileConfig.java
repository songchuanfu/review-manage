package com.yirong.review.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yirong.csp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author hmq
 * @Company 福建亿榕信息技术有限公司
 * @since 2022/4/1
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("rm_file_config")
public class FileConfig extends BaseEntity {

    /**
	 * 
	 */
	private static final long serialVersionUID = -2846438310330331388L;

	/**
     * 允许的上传类型
     */
    private String allowFiles;

    /**
     * 抓取远程图片过滤的IP
     */
    private String filterIp;

    /**
     * 文件的类型
     */
    private String fileType;

    /**
     * 文件允许的最大数据 单位M
     */
    private int maxSize;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 业务ID
     */
    private String bizId;





}
