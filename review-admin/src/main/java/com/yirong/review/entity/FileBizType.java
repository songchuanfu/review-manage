package com.yirong.review.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yirong.csp.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author hmq
 * @Company 福建亿榕信息技术有限公司
 * @since 2022/4/1
 */

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("rm_file_biz_type")
public class FileBizType extends BaseEntity {

    /**
	 * 
	 */
	private static final long serialVersionUID = 4457527300883921024L;

	/**
     * 父ID
     */
    private String pid;

    /**
     * 是否内置
     */
    private String isSys;

    /**
     * 文件上传参数名
     */
    private String fileKey;

    /**
     * 文件上传参数值
     */
    private String fileValue;

    /**
     * 名称
     */
    private String fileName;

    /**
     * 是否显示 0不显示1显示
     */
    private String isShow;

    /**
     * 省网ID
     */
    private String province;
}
