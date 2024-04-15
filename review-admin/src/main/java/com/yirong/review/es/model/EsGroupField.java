package com.yirong.review.es.model;

import lombok.Getter;
import lombok.Setter;

/**
 * @author cyf
 * @Company 福建亿榕信息科技有限公司
 * @date 2020/3/12 20:16
 * @description 封装分组字段
 * @modified
 */
@Getter
@Setter
public class EsGroupField {

    /**
     * 分组字段名称
     */
    private String fieldName;

    /**
     * 返回个数，默认前10个
     */
    private int size = 10;

    
    /**
     * 构建分组字段对象
     * @param fieldName 字段名称
     */
    public EsGroupField(String fieldName){
        this.fieldName = fieldName;
        this.size = 10;
    }

    /**
     * 构建分组对象
     * @param fieldName 字段名称
     * @param size 返回个数
     */
    public EsGroupField(String fieldName, int size){
        this.fieldName = fieldName;
        this.size = size;
    }

	public EsGroupField() {
		super();
	}
}
