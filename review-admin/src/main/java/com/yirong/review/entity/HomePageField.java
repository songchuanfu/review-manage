package com.yirong.review.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * @author hmq
 * @Company 福建亿榕信息科技有限公司
 * @date 2020/3/12 20:16
 * @description 首页字段
 * @modified
 */
@Getter
@Setter
public class HomePageField {

    /**
     * 数据类型 1网评任务发布 2网评任务反馈 3制作任务发布 4制作任务反馈
     */
    private String dataType;

    /**
     * 任务标题
     */
    private String title;

    /**
     * 任务要求
     */
    private String demandName;

    /**
     * 发布时间、创建时间
     */
    private String dataTime;

    /**
     * 完成期限
     */
    private String endTime;

    /**
     * 数据id
     */
    private String dataId;



	public HomePageField() {
		super();
	}
}
