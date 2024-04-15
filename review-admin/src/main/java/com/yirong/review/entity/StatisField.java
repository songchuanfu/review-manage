package com.yirong.review.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * @author hmq
 * @Company 福建亿榕信息科技有限公司
 * @date 2020/3/12 20:16
 * @description 统计表字段
 * @modified
 */
@Getter
@Setter
public class StatisField {

    /**
     * 单位id
     */
    private String unitId;

    /**
     * 单位名称
     */
    private String unitName;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 用户id
     */
    private String userId;
    /**
     * 用户名称
     */
    private String userName;

    /**
     * 任务总数
     */
    private Integer taskNum=0;

    /**
     * 任务完成数
     */
    private Integer taskDoneNum=0;

    /**
     * 任务完成人次数
     */
    private Integer taskPersonNum=0;
    /**
     * 任务未完成人次数
     */
    private Integer taskPersonNoNum=0;
    /**
     * 网评制作完成次数
     */
    private Integer makePersonNum=0;

    /**
     * 任务完成率
     */
    private Double taskDoneRate=0.0;

    /**
     * 优秀网评数量
     */
    private Integer excellentNum=0;


    //=====统计分析-任务情况===
    /**
     * 执行状态0未完成 1执行中 2完成
     */
    private String executeStatus;
    private Integer rwqkNum;
    private String rwqkRate;

	public StatisField() {
		super();
	}
}
