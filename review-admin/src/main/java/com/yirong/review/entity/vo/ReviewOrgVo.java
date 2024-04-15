package com.yirong.review.entity.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yirong.csp.admin.vo.OrgnizationVo;
import com.yirong.csp.common.entity.BaseEntity;
import lombok.Data;

import java.util.Date;

/**
 * 任务自动反馈账号表
 */
@Data
public class ReviewOrgVo extends OrgnizationVo {

    /**
     * 数量
     */
    private Integer count;


}
