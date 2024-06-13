/*
package com.yirong.review.es.model;


import com.yirong.review.es.config.EsSearchConfig;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;

*/
/**
 * 封装ES检查条件对象
 * 支持分页、高亮、排序、自定义返回字段、过滤字段
 * 版权所有：福建亿榕信息技术有限公司
 * @author cyf
 *//*

@Data
@Builder
@RequiredArgsConstructor
@AllArgsConstructor
public class EsSearchRequest {

    */
/**
     * 指定索引
     *//*

    @Builder.Default
    private String indexName = EsSearchConfig.indexName;

    */
/**
     * 指定查询类型数组
     *//*

    @Builder.Default
    private String[] types = EsSearchConfig.indexTypes;

    */
/**
     * 查询对象，默认查询所有
     *//*

    @Builder.Default
    private QueryBuilder queryBuilder = QueryBuilders.matchAllQuery();

    */
/**
     * 当前页码,默认第一页
     *//*

    @Builder.Default
    private Integer curPage = 1;

    */
/**
     * 每页大小，默认每页10条
     *//*

    @Builder.Default
    private Integer pageSize = 10;

    */
/**
     * 是否分页
     *//*

    @Builder.Default
    private Boolean isPage = true;

    */
/**
     * 高亮信息
     *//*

    private EsHighLight esHighLight;


    */
/**
     * 指定返回字段
     *//*

    private String[] includes;

    */
/**
     * 指定过滤字段
     *//*

    private String[] excludes;

    */
/**
     * 排序对象
     *//*

    private EsSort esSort;
    */
/**
     * 是否优先展示
     *//*

    @Builder.Default
    private Boolean isPriority = false;

}
*/
