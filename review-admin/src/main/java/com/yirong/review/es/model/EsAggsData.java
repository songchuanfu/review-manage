package com.yirong.review.es.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author cyf
 * @Company 福建亿榕信息科技有限公司
 * @date 2020/3/11 16:08
 * @description Es聚合结果封装
 * @modified
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class EsAggsData {

    /**
     * bucket中的key
     */
    private String name;

    /**
     * bucket中的docCount
     */
    private long count;

    /**
     * 子聚合数据
     */
    private Map<String, List<EsAggsData>> subAggs;

    public EsAggsData(String name, long count){
        this.name = name;
        this.count = count;
    }

}
