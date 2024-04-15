package com.yirong.review.es.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 说	明：es查询结果
 * 版权所有：福建亿榕信息技术有限公司
 * @author cyf
 */
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public  class EsSearchResponse<T> {

	/**
	 * 数据集合
	 */
	private List<T> list;

	/**
	 * 总数
	 */
	private long count;


	/**
	 * 某次查询结果的缓存id，用于更高性能的取出该批记录
	 */
	private String scrollId;

	public EsSearchResponse(List<T> list , long count){
		this.list = list;
		this.count = count;
	}

	public EsSearchResponse(List<T> list , long count, String scrollId){
		this.list = list;
		this.count = count;
		this.scrollId = scrollId;
	}

}
