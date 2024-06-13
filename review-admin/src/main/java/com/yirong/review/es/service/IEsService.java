/*
package com.yirong.review.es.service;

import com.yirong.csp.common.entity.User;
import com.yirong.review.es.model.*;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.delete.DeleteResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.search.Scroll;

import java.util.List;
import java.util.Map;

*/
/**
 * @author cyf
 * @Company 福建亿榕信息技术有限公司
 * @date 2020/3/10 9:34
 * @description Es检索服务接口
 * @modified
 *//*

public interface IEsService {

    public boolean add(EsArticleData data) throws Exception;
    public boolean addBatch(List<EsArticleData> dataList);
    */
/**
     * Es搜索服务：支持分页、高亮、排序、自定义返回字段、过滤字段等查询方式
     *
     * @param request 封装请求对象
     * @param clz     结果数据泛型对象映射
     * @return
     * @throws Exception
     *//*

    <T extends EsBaseData> EsSearchResponse<T> search(EsSearchRequest request, Class<T> clz) throws Exception;

    <T extends EsBaseData> EsSearchResponse<T> searchOne(EsSearchRequest request, Class<T> clz) throws Exception;

    */
/**
     * 原生查询
     *
     * @param searchRequest 原生查询对象
     * @param clz           结果数据泛型对象映射
     * @return
     * @throws Exception
     *//*

    <T extends EsBaseData> EsSearchResponse<T> search(SearchRequest searchRequest, Class<T> clz) throws Exception;

    */
/**
     * 分组统计（支持二级分组）
     * 类似SQL：group by firstField, secondField
     *
     * @param esSearchRequest 查询条件
     * @param fieldList      分组字段列表
     *                        非关键词字段需要加上.keyword
     * @return
     * @throws Exception
     *//*

    List<Map<String, Object>> groupBy(EsSearchRequest esSearchRequest, List<EsGroupField> fieldList) throws Exception;
    //
    public List<Map<String, Object>> groupByWithTotal(EsSearchRequest esSearchRequest, List<EsGroupField> fieldList) throws Exception;
    */
/**
     * 根据Id获取数据
     *
     * @param user 用户
     * @param index  esIndex
     * @param id    Id
     * @param clz   结果数据泛型对象映射
     * @return
     * @throws Exception
     *//*

    <T extends EsBaseData> T getById(User user, String index, String id, Class<T> clz) throws Exception;

    */
/**
     * 批量Id获取数据
     *
     * @param index 索引
     * @param type  类型
     * @param ids   id列表
     * @param clz   结果数据泛型对象映射
     * @return
     * @throws Exception
     *//*

    <T extends EsBaseData> List<T> getByIds(String index, String type, List<String> ids, Class<T> clz) throws Exception;

    */
/**
     * 更新Es数据
     * @param esData Es数据对象
     * @return
     * @throws Exception
     *//*

    <T extends EsBaseData> UpdateResponse update(T esData) throws Exception;


    */
/**
     * 批量更新Es数据
     * @param esDataList Es数据列表
     * @throws Exception
     *//*

    <T extends EsBaseData> BulkResponse updateBatch(List<T> esDataList) throws Exception;

    */
/**
     * 删除Es数据
     * @param indexName 索引
     * @param indexType 类型
     * @param esId Id
     * @return
     * @throws Exception
     *//*

    DeleteResponse delete(String indexName, String indexType, String esId) throws Exception;

    long deleteByQuery(QueryBuilder queryBuilder) throws Exception;

    */
/**
     * 构造查询语句
     * @param model 查询条件
     * @param user 查询条件
     * @return
     *//*

    BoolQueryBuilder createQueryBuilder(EsRequestModel model);

    */
/**
     * 湖北城市简写es旧数据更新
     *//*

//    Result updateHbCity();

    */
/**
     * 原生Scroll查询
     *
     * @param searchRequest 原生查询对象
     * @param clz           结果数据泛型对象映射
     * @param scroll
     * @return
     * @throws Exception
     *//*

    <T extends EsBaseData> EsSearchResponse<T> searchScroll(SearchRequest searchRequest, Class<T> clz, Scroll scroll) throws Exception;

    */
/**
     *
     * @param group
     * @return
     *//*

    String getNotTopicGroup(String group);

}
*/
