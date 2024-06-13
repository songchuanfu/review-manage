/*
package com.yirong.review.es.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yirong.csp.common.entity.User;
import com.yirong.review.constant.Constants;
import com.yirong.review.es.config.EsSearchConfig;
import com.yirong.review.es.model.*;
import com.yirong.review.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.action.admin.indices.get.GetIndexRequest;
import org.elasticsearch.action.admin.indices.get.GetIndexResponse;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.delete.DeleteResponse;
import org.elasticsearch.action.get.GetResponse;
import org.elasticsearch.action.get.MultiGetItemResponse;
import org.elasticsearch.action.get.MultiGetRequest;
import org.elasticsearch.action.get.MultiGetResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.*;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.text.Text;
import org.elasticsearch.common.unit.TimeValue;
import org.elasticsearch.common.xcontent.XContentType;
import org.elasticsearch.index.query.*;
import org.elasticsearch.index.reindex.BulkByScrollResponse;
import org.elasticsearch.index.reindex.DeleteByQueryRequest;
import org.elasticsearch.rest.RestStatus;
import org.elasticsearch.search.Scroll;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.Aggregation;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.Aggregator;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedLongTerms;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.cardinality.CardinalityAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.cardinality.ParsedCardinality;
import org.elasticsearch.search.aggregations.pipeline.bucketsort.BucketSortPipelineAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightField;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.io.IOException;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

*/
/**
 * @author cyf
 * @Company 福建亿榕信息技术有限公司
 * @date 2020/3/10 9:56
 * @description Es检索服务类
 * @modified
 *//*

@Service
@Slf4j
public class EsServiceImpl implements IEsService {

//    @Autowired
//    private IWarnConfigService warnConfigService;
    @Autowired
    private RestHighLevelClient restHighLevelClient;
//    @Autowired
//    private ITopicalConfigService topicalConfigService;
//    @Autowired
//    private ILyrYqProvinceService lLyrYqProvinceService;
//    @Autowired
//    private INoticeService noticeService;

    @Value("${elasticsearch.index.split-unit:month}")
    private String indexSplitUnit;

    //单条新增
    @Override
    public boolean add(EsArticleData data) throws Exception {
        if (data == null) {
            throw new Exception("data 不能为空");
        }
        if (StringUtils.isEmpty(data.getId())) {
            throw new Exception("id 不能为空");
        }
        IndexRequest indexRequest = new IndexRequest(EsSearchConfig.indexName, EsSearchConfig.indexTypes[0], data.getId());
        indexRequest.source(JSON.toJSONString(data), XContentType.JSON);
        boolean res = true;
        try {
            restHighLevelClient.index(indexRequest);
        } catch (IOException e) {
            res = false;
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return res;
    }

    @Override
    public boolean addBatch(List<EsArticleData> dataList) {
        if (CollectionUtils.isEmpty(dataList)) {
            return true;
        }
        long count = dataList.stream().filter(item -> StringUtils.isEmpty(item.getId())).count();
        if (count > 0) {
            throw new RuntimeException("数据格式不正确，id必填");
        }
        BulkRequest request = new BulkRequest();
        dataList.forEach(item -> {
            String source = JSON.toJSONString(item);
            request.add(new IndexRequest(EsSearchConfig.indexName, EsSearchConfig.indexTypes[0], item.getId()).source(source, XContentType.JSON));
        });
        try {
            restHighLevelClient.bulk(request, RequestOptions.DEFAULT);
        } catch (Exception e) {
            log.error("es add batch data filed{}", e);
            throw new RuntimeException("批量新增失败");
        }
        log.info("插入数据----------------------{}", request.requests().size());
        return true;
    }

    */
/**
     * Es搜索服务：支持分页、高亮、排序、自定义返回字段、过滤字段、聚合等查询方式
     * @param request 封装请求对象
     * @param clz     返回数据对象
     * @return
     * @throws Exception
     *//*

    @Override
    public <T extends EsBaseData> EsSearchResponse<T> search(EsSearchRequest request, Class<T> clz) throws Exception {

        QueryBuilder queryBuilder = request.getQueryBuilder();
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(queryBuilder);

        //是否需要分页查询
        if (request.getIsPage()) {
            //设置分页属性
            sourceBuilder.from((request.getCurPage() - 1) * request.getPageSize());
            sourceBuilder.size(request.getPageSize());
        }

        //设置高亮
        if (request.getEsHighLight() != null) {
            EsHighLight esHighLight = request.getEsHighLight();
            HighlightBuilder highlightBuilder = new HighlightBuilder();
            //高亮字段
            esHighLight.getFields().forEach(highlightBuilder::field);
            highlightBuilder.numOfFragments(0);
            //高亮前后缀
            highlightBuilder.preTags(esHighLight.getPreTag())
                    .postTags(esHighLight.getPostTag())
                    .fragmentSize(esHighLight.getFragmentSize());
            sourceBuilder.highlighter(highlightBuilder);
        }

        //设定返回source
        if (request.getExcludes() != null || request.getIncludes() != null) {
            sourceBuilder.fetchSource(request.getIncludes(), request.getExcludes());
        }


        //排序
        if (request.getEsSort() != null) {
            //是否按Id排序
            AtomicBoolean isIdSort = new AtomicBoolean(false);
            EsSort esSort = request.getEsSort();
            List<EsSort.Sort> sortList = esSort.getSorts();
            sortList.forEach(order -> {
                if ("_id".equals(order.getField()) || "_id".equals(order.getField())) {
                    isIdSort.set(true);
                }
                sourceBuilder.sort(new FieldSortBuilder(order.getField()).order(order.getOrder()));
            });
            //没有按ID排序，则增加一个Id排序，以确保排序唯一性
            if (!isIdSort.get()) {
                sourceBuilder.sort(new FieldSortBuilder("_id").order(SortOrder.DESC));
            }
        }

        //创建查询对象，并指定索引
        SearchRequest searchRequest = new SearchRequest(request.getIndexName());
        log.info("query index ===>" + request.getIndexName());
        //指定类型
        searchRequest.types(request.getTypes());
        searchRequest.source(sourceBuilder);
        return search(searchRequest, clz);
    }

    @Override
    public <T extends EsBaseData> EsSearchResponse<T> searchOne(EsSearchRequest request, Class<T> clz) throws Exception {

        QueryBuilder queryBuilder = request.getQueryBuilder();
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(queryBuilder);

        //是否需要分页查询
        if (request.getIsPage()) {
            //设置分页属性
            sourceBuilder.from((request.getCurPage() - 1) * request.getPageSize());
            sourceBuilder.size(request.getPageSize());
        }

        //设置高亮
        if (request.getEsHighLight() != null) {
            EsHighLight esHighLight = request.getEsHighLight();
            HighlightBuilder highlightBuilder = new HighlightBuilder();
            highlightBuilder.numOfFragments(0);
            //高亮字段
            esHighLight.getFields().forEach(highlightBuilder::field);
            //高亮前后缀
            highlightBuilder.preTags(esHighLight.getPreTag())
                    .postTags(esHighLight.getPostTag())
                    .fragmentSize(esHighLight.getFragmentSize());
            sourceBuilder.highlighter(highlightBuilder);
        }

        //设定返回source
        if (request.getExcludes() != null || request.getIncludes() != null) {
            sourceBuilder.fetchSource(request.getIncludes(), request.getExcludes());
        }

        //排序
        if (request.getEsSort() != null) {
            //是否按Id排序
            AtomicBoolean isIdSort = new AtomicBoolean(false);
            EsSort esSort = request.getEsSort();
            List<EsSort.Sort> sortList = esSort.getSorts();
            sortList.forEach(order -> {
                if ("_id".equals(order.getField()) || "_id".equals(order.getField())) {
                    isIdSort.set(true);
                }
                sourceBuilder.sort(new FieldSortBuilder(order.getField()).order(order.getOrder()));
            });
            //没有按ID排序，则增加一个Id排序，以确保排序唯一性
            if (!isIdSort.get()) {
                sourceBuilder.sort(new FieldSortBuilder("_id").order(SortOrder.DESC));
            }
        }

        //创建查询对象，并指定索引
        SearchRequest searchRequest = new SearchRequest(request.getIndexName());
        //指定类型
        searchRequest.types(request.getTypes());
        searchRequest.source(sourceBuilder);
        log.info("query index ===>" + request.getIndexName());
        return search(searchRequest, clz);
    }

    */
/**
     * 原生查询
     * @param searchRequest 原生查询对象
     * @param clz           结果数据泛型映射
     * @return
     * @throws Exception
     *//*

    @Override
    public <T extends EsBaseData> EsSearchResponse<T> search(SearchRequest searchRequest, Class<T> clz) throws Exception {
        log.info("query={}", searchRequest.source());
        SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        log.debug("response={}", searchResponse);
        //如果请求成功
        RestStatus status = searchResponse.status();
        log.info("请求状态={}", status.getStatus());
        if (status.getStatus() == RestStatus.OK.getStatus()) {
            //获取结果
            SearchHits searchHits = searchResponse.getHits();
            //获取总数
            long totalHits = searchHits.getTotalHits();
            //结果数组
            SearchHit[] hits = searchHits.getHits();
            List<T> retList = new ArrayList<>();
            for (SearchHit hit : hits) {
                //将Json数据转化为实体对象
                JSONObject jsonObject = JSON.parseObject(hit.getSourceAsString());
                T t = jsonObject.toJavaObject(clz);

                if (t != null) {
                    //返回ES三要素（索引、类型、id)
                    t.setEsIndexName(hit.getIndex());
                    t.setEsTypeName(hit.getType());
                    t.setEsId(hit.getId());
                    //显示高亮
                    if (searchRequest.source().highlighter() != null) {
                        Map<String, List<String>> highMap = new HashMap<>(10);
                        //获取高亮部分
                        Map<String, HighlightField> hmap = hit.getHighlightFields();
                        hmap.forEach((k, v) -> {
                            Text[] texts = v.fragments();
                            List<String> fragments = new ArrayList<>();
                            for (Text text : texts) {
                                String text_str = text.toString().replaceAll("<div>", "")
                                        .replaceAll("</div>", "");
                                fragments.add(text_str);
                            }
                            highMap.put(v.name(), fragments);
                        });
                        //设置高亮数据
                        t.setEsHighlight(highMap);
                    }
                    //数据转化，由具体类实现
                    t.setShowProperties();
                    retList.add(t);
                }
            }
            return new EsSearchResponse<>(retList, totalHits);
        }
        return null;
    }

    */
/**
     * 分组统计（支持二级分组）
     * 类似SQL：group by media_type, pub_date
     * @param esSearchRequest 查询条件
     * @param fieldList       分组字段列表 非关键词字段需要加上.keyword
     * @return
     * @throws Exception
     *//*

    @Override
    public List<Map<String, Object>> groupBy(EsSearchRequest esSearchRequest, List<EsGroupField> fieldList) throws Exception {

        Assert.notNull(fieldList, "分组字段不能为空");
        SearchRequest searchRequest = new SearchRequest();
        //查询条件
        QueryBuilder queryBuilder = esSearchRequest.getQueryBuilder();
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        //是否需要分页查询
//        if (esSearchRequest.getIsPage()) {
//            //设置分页属性
//            sourceBuilder.from((esSearchRequest.getCurPage() - 1) * esSearchRequest.getPageSize());
//            sourceBuilder.size(esSearchRequest.getPageSize());
//        }
        sourceBuilder.query(queryBuilder);

        if (fieldList.size() > 0) {
            //一级分组 executionHint使用这个是因为目前筛选出来的数据是比较少的，用map会比较快，如果筛选出来的数据多那么去除executionHint("map")使用默认的
            TermsAggregationBuilder aggregationBuilder = AggregationBuilders.terms("aggs_" + fieldList.get(0).getFieldName().replaceAll(".keyword", ""))
                    .field(fieldList.get(0).getFieldName()).size(fieldList.get(0).getSize()).executionHint("map").collectMode(Aggregator.SubAggCollectionMode.BREADTH_FIRST);
//            if (fieldList.get(0).getFieldName().indexOf("publish_time") != -1) {
//                aggregationBuilder.format("yyyy-MM-dd");
//            }
            if (fieldList.size() > 1) {
                //二级分组
                if (fieldList != null && StringUtils.isNotEmpty(fieldList.get(1).getFieldName())) {
                    aggregationBuilder.subAggregation(AggregationBuilders.terms("aggs_" + fieldList.get(1).getFieldName().replaceAll(".keyword", ""))
                            .field(fieldList.get(1).getFieldName()).size(fieldList.get(1).getSize()).executionHint("map"));
                }
            }
//            sourceBuilder.size(0).aggregation(aggregationBuilder);
            sourceBuilder.aggregation(aggregationBuilder);
            searchRequest.source(sourceBuilder).indices(esSearchRequest.getIndexName()).types(esSearchRequest.getTypes());
            log.info("index====>" + esSearchRequest.getIndexName() + "  query={}", searchRequest.source());
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            log.info("response={}", searchResponse);

            //处理聚合结果
            Aggregations aggregations = searchResponse.getAggregations();
            List<Map<String, Object>> list = getAggsDataList(aggregations);
            return list;
        }
        return null;
    }

    //
    @Override
    public List<Map<String, Object>> groupByWithTotal(EsSearchRequest esSearchRequest, List<EsGroupField> fieldList) throws Exception {

        Assert.notNull(fieldList, "分组字段不能为空");

        SearchRequest searchRequest = new SearchRequest();
        //查询条件
        QueryBuilder queryBuilder = esSearchRequest.getQueryBuilder();
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        sourceBuilder.query(queryBuilder);

        if (fieldList.size() > 0) {
            //一级分组

            TermsAggregationBuilder aggregationBuilder = AggregationBuilders.terms("aggs_" + fieldList.get(0).getFieldName().replaceAll(".keyword", ""))
                    .field(fieldList.get(0).getFieldName()).size(10000000);

            if (fieldList.get(0).getFieldName().indexOf("publish_time") != -1) {
                aggregationBuilder.format("yyyy-MM");
            }
//            if (fieldList.size() > 1) {
//                //二级分组
//                if (fieldList != null && StringUtils.isNotEmpty(fieldList.get(1).getFieldName())) {
//                    aggregationBuilder.subAggregation(AggregationBuilders.terms("aggs_" + fieldList.get(1).getFieldName().replaceAll(".keyword", ""))
//                            .field(fieldList.get(1).getFieldName()).size(fieldList.get(1).getSize()));
//                }
//            }
            //是否需要分页查询
            if (esSearchRequest.getIsPage()) {
                //设置分页属性
//                sourceBuilder.from((esSearchRequest.getCurPage() - 1) * esSearchRequest.getPageSize());
//                sourceBuilder.size(esSearchRequest.getPageSize());
                int from = (esSearchRequest.getCurPage() - 1) * esSearchRequest.getPageSize();
                int size = esSearchRequest.getPageSize();
                aggregationBuilder.subAggregation(new BucketSortPipelineAggregationBuilder("bucket_truncate",null).from(from).size(size));
            }
            //加载分组后的总数
            CardinalityAggregationBuilder cardinalityAggregationBuilder = AggregationBuilders.cardinality("groupCount").field(fieldList.get(0).getFieldName().replaceAll(".keyword", "")).precisionThreshold(100000);
            sourceBuilder.aggregation(aggregationBuilder).aggregation(cardinalityAggregationBuilder);

            searchRequest.source(sourceBuilder).indices(esSearchRequest.getIndexName()).types(esSearchRequest.getTypes());
            log.info("index =====>" + esSearchRequest.getIndexName() + "   query={}", searchRequest.source());
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            log.info("response={}", searchResponse);

            //处理聚合结果
            Aggregations aggregations = searchResponse.getAggregations();

            List<Map<String, Object>> list = getAggsDataList(aggregations);
            //记录总数
//            SearchHits searchHits = searchResponse.getHits();
//            Long total = searchHits.getTotalHits();
//            Map<String, Object> it = new HashMap<String, Object>();
//            it.put("name", "total");
//            it.put("count", total);
//            list.add(it);
            //
            return list;
        }
        return null;
    }

    */
/*
     * @Override public <T extends EsBaseData> T getById(String index, String type,
     * String id, Class<T> clz) throws Exception { GetRequest getRequest = new
     * GetRequest(index, type, id); GetResponse getResponse =
     * restHighLevelClient.get(getRequest, RequestOptions.DEFAULT); if
     * (getResponse.isExists()) { return
     * JsonUtils.string2Obj(getResponse.getSourceAsString(), clz); } return null; }
     *//*

    @Override
    public <T extends EsBaseData> T getById(User user, String index, String id, Class<T> clz) throws Exception {
        EsSearchRequest.EsSearchRequestBuilder searchRequestBuilder = EsSearchRequest.builder();
        //bool的子句
        EsRequestModel model = new EsRequestModel();
        BoolQueryBuilder boolQueryBuilder = this.createQueryBuilder(model);
        if (StringUtils.isNotEmpty(id)) {
            TermQueryBuilder termQueryBuilder = QueryBuilders.termQuery("id", id);
            boolQueryBuilder.must(termQueryBuilder);
        }
        EsSearchRequest searchRequest = searchRequestBuilder.queryBuilder(boolQueryBuilder).build();
        searchRequest.setIndexName(StringUtils.isEmpty(index)?model.getIndexAlias():index);
        searchRequest.setPageSize(1);
        searchRequest.setCurPage(1);
        try {
            EsSearchResponse response = this.searchOne(searchRequest, EsArticleData.class);
            if (response != null && response.getCount() > 0) {
                List<EsArticleData> esList = response.getList();
                return (T) esList.get(0);
            }
        } catch (Exception e) {
            // TODO Auto-generated catch block
            log.error("es id获取数据失败", e);
        }
        return null;
    }

    @Override
    public <T extends EsBaseData> List<T> getByIds(String index, String type, List<String> ids, Class<T> clz) throws Exception {
        MultiGetRequest request = new MultiGetRequest();
        ids.forEach(id -> {
            request.add(new MultiGetRequest.Item(index, type, id));
        });
        MultiGetResponse response = restHighLevelClient.mget(request, RequestOptions.DEFAULT);
        List<T> list = new ArrayList<>();
        if (response != null) {
            MultiGetItemResponse[] itemResponses = response.getResponses();
            for (MultiGetItemResponse itemResponse : itemResponses) {
                GetResponse getResponse = itemResponse.getResponse();
                if (getResponse.isExists()) {
                    list.add(JsonUtils.string2Obj(getResponse.getSourceAsString(), clz));
                }
            }
        }
        return list;
    }

    */
/**
     * 更新Es数据
     * @param esData Es数据对象
     * @return
     * @throws Exception
     *//*

    @Override
    public <T extends EsBaseData> UpdateResponse update(T esData) throws Exception {
        if (StringUtils.isEmpty(esData.getEsId())) {
            throw new Exception("esId不能为空！");
        }
        UpdateRequest updateRequest = new UpdateRequest(esData.getEsIndexName(), esData.getEsTypeName(), esData.getEsId());
        Map<String, Object> docMap = getFieldValue(esData);
        updateRequest.doc(docMap);
        //设置等待更新才完成返回结果，（es更新有延迟）
        updateRequest.setRefreshPolicy("wait_for");
        UpdateResponse updateResponse = restHighLevelClient.update(updateRequest, RequestOptions.DEFAULT);
        log.info("update result = {}", updateResponse.getResult());
        return updateResponse;
    }

    */
/**
     * 批量更新Es数据
     * @param esDataList Es数据列表
     * @throws Exception
     *//*

    @Override
    public <T extends EsBaseData> BulkResponse updateBatch(List<T> esDataList) throws Exception {
        BulkRequest bulkRequest = new BulkRequest();

        esDataList.forEach(esData -> {
            UpdateRequest updateRequest = null;
            try {
                updateRequest = new UpdateRequest(esData.getEsIndexName(), esData.getEsTypeName(), esData.getEsId()).doc(getFieldValue(esData));
                bulkRequest.add(updateRequest);
            } catch (IllegalAccessException e) {
                log.error("es批量更新异常", e);
            }
        });

        BulkResponse bulkResponse = restHighLevelClient.bulk(bulkRequest, RequestOptions.DEFAULT);
        return bulkResponse;
    }

    */
/**
     * 删除Es数据
     * @param indexName 索引
     * @param indexType 类型
     * @param esId      Id
     * @return
     * @throws Exception
     *//*

    @Override
    public DeleteResponse delete(String indexName, String indexType, String esId) throws Exception {
        if (org.springframework.util.StringUtils.isEmpty(esId)) {
            throw new Exception("esId 不能为空");
        }
        DeleteRequest deleteRequest = new DeleteRequest(indexName, indexType, esId);
        deleteRequest.setRefreshPolicy("wait_for");
        DeleteResponse deleteResponse = restHighLevelClient.delete(deleteRequest, RequestOptions.DEFAULT);
        log.info("delete result = {}", deleteResponse.getResult());
        return deleteResponse;
    }

    @Override
    public long deleteByQuery(QueryBuilder queryBuilder) throws Exception {
        //参数为索引名，可以不指定，可以一个，可以多个
        DeleteByQueryRequest request = new DeleteByQueryRequest(EsSearchConfig.indexName);
        // 更新最大文档数
        request.setSize(10);
        // 批次大小
        request.setBatchSize(1000);
        // 并行
        request.setSlices(2);
        // 使用滚动参数来控制“搜索上下文”存活的时间
        request.setScroll(TimeValue.timeValueMinutes(10));
        // 超时
        request.setTimeout(TimeValue.timeValueMinutes(2));
        // 刷新索引
        request.setRefresh(true);
        //条件
        request.setQuery(queryBuilder);
        try {
            BulkByScrollResponse response = restHighLevelClient.deleteByQuery(request, RequestOptions.DEFAULT);
            return response.getStatus().getUpdated();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return -1;
    }

    */
/**
     * 将对象转成Map映射
     *//*

    private Map<String, Object> getFieldValue(Object obj) throws IllegalAccessException {
        Map retMap = new HashMap();
        Field[] fs = obj.getClass().getDeclaredFields();
        for (Field f : fs) {
            if (!"serialVersionUID".equals(f.getName())) {
                f.setAccessible(true);
                if (f.get(obj) != null) {
                    retMap.put(f.getName(), f.get(obj));
                }
            }
        }
        return retMap;
    }

    */
/**
     * 将ES集合结果转化成列表
     * @param aggregations
     * @return
     *//*

    private List<Map<String, Object>> getAggsDataList(Aggregations aggregations) {
        List<Map<String, Object>> retList = new ArrayList<>();
        List<Aggregation> aggregationList = aggregations.asList();
        if (aggregationList != null && aggregationList.size() > 0) {
            //            Aggregation aggregation = aggregationList.get(0);
            for (Aggregation aggregation : aggregationList){
                if (aggregation instanceof ParsedStringTerms) {
                    //获取一级buckets
                    List<ParsedStringTerms.ParsedBucket> buckets = (List<ParsedStringTerms.ParsedBucket>) ((ParsedStringTerms) aggregation).getBuckets();
                    List<Map<String, Object>> tmpList = new ArrayList<>();
                    tmpList = buckets.stream().map(bucket -> {
                        Map<String, Object> map = new HashMap<>(3);
                        map.put("name", bucket.getKeyAsString());
                        map.put("count", bucket.getDocCount());
                        //处理二级分组
                        Aggregations subAggregations = bucket.getAggregations();
                        if (subAggregations != null && subAggregations.asList().size() > 0) {
                            //存在子聚合
                            Aggregation subAgg = subAggregations.asList().get(0);
                            List<ParsedStringTerms.ParsedBucket> subBuckets = (List<ParsedStringTerms.ParsedBucket>) ((ParsedStringTerms) subAgg).getBuckets();
                            List<Map<String, Object>> subBucketList = subBuckets.stream().map(subBucket -> {
                                Map<String, Object> subBucketMap = new HashMap<>(2);
                                subBucketMap.put("name", subBucket.getKeyAsString());
                                subBucketMap.put("count", subBucket.getDocCount());
                                return subBucketMap;
                            }).collect(Collectors.toList());
                            map.put("child", subBucketList);
                        }
                        return map;
                    }).collect(Collectors.toList());
                    retList.addAll(tmpList);
                } else if (aggregation instanceof ParsedLongTerms) {
                    //获取一级buckets
                    List<ParsedLongTerms.ParsedBucket> buckets = (List<ParsedLongTerms.ParsedBucket>) ((ParsedLongTerms) aggregation).getBuckets();
                    List<Map<String, Object>> tmpList = new ArrayList<>();
                    tmpList = buckets.stream().map(bucket -> {
                        Map<String, Object> map = new HashMap<>(3);
                        map.put("name", bucket.getKeyAsString());
                        map.put("count", bucket.getDocCount());
                        //处理二级分组
                        Aggregations subAggregations = bucket.getAggregations();
                        if (subAggregations != null && subAggregations.asList().size() > 0) {
                            //存在子聚合
                            Aggregation subAgg = subAggregations.asList().get(0);
                            List<ParsedStringTerms.ParsedBucket> subBuckets = (List<ParsedStringTerms.ParsedBucket>) ((ParsedStringTerms) subAgg).getBuckets();
                            List<Map<String, Object>> subBucketList = subBuckets.stream().map(subBucket -> {
                                Map<String, Object> subBucketMap = new HashMap<>(2);
                                subBucketMap.put("name", subBucket.getKeyAsString());
                                subBucketMap.put("count", subBucket.getDocCount());
                                return subBucketMap;
                            }).collect(Collectors.toList());
                            map.put("child", subBucketList);
                        }
                        return map;
                    }).collect(Collectors.toList());
                    retList.addAll(tmpList);
                }
                else if (aggregation instanceof ParsedCardinality){
                    long count = ((ParsedCardinality) aggregation).getValue();
                    String name = ((ParsedCardinality) aggregation).getName();
                    Map<String, Object> map = new HashMap<>(1);
                    map.put("name", name);
                    map.put("count", count);
                    retList.add(map);
                }
            }
        }
        return retList;
    }


    */
/**
     * 构造查询语句
     * @param model 查询条件
     * @return
     *//*

    @Override
    public BoolQueryBuilder createQueryBuilder(EsRequestModel model) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        if (StringUtils.isNotEmpty(model.getTitle())) {
            MatchQueryBuilder matchQueryBuilder = QueryBuilders.matchQuery("title", model.getTitle());
            boolQueryBuilder.must(matchQueryBuilder);
        }

        if (StringUtils.isNotEmpty(model.getDemandName())) {
            MatchQueryBuilder matchQueryBuilder = QueryBuilders.matchQuery("demandName", model.getDemandName());
            boolQueryBuilder.must(matchQueryBuilder);
        }

        if (StringUtils.isNotEmpty(model.getTaskId())) {
            TermQueryBuilder termQueryBuilder = QueryBuilders.termQuery("taskId", model.getTaskId());
            boolQueryBuilder.must(termQueryBuilder);
        }

        if (StringUtils.isNotEmpty(model.getUserId())) {
            TermQueryBuilder termQueryBuilder = QueryBuilders.termQuery("userId", model.getUserId());
            boolQueryBuilder.must(termQueryBuilder);
        }

        if (StringUtils.isNotEmpty(model.getDelFlag())) {
            TermQueryBuilder termQueryBuilder = QueryBuilders.termQuery("delFlag", model.getDelFlag());
            boolQueryBuilder.must(termQueryBuilder);
        }

        if (StringUtils.isNotEmpty(model.getBackStatus())) {
            TermQueryBuilder termQueryBuilder = QueryBuilders.termQuery("backStatus", model.getBackStatus());
            boolQueryBuilder.must(termQueryBuilder);
        }
        if (StringUtils.isNotEmpty(model.getBeginTimestr()) && StringUtils.isNotEmpty(model.getEndTimestr())) {
            RangeQueryBuilder rangeQueryBuilder = QueryBuilders.rangeQuery("createTime").gte(model.getBeginTimestr()).lte(model.getEndTimestr());
            boolQueryBuilder.filter(rangeQueryBuilder);
        }

        if (StringUtils.isNotEmpty(model.getGtEndTime())) {
            RangeQueryBuilder rangeQueryBuilder = QueryBuilders.rangeQuery("endTime").gte(model.getGtEndTime() + " 00:00:00");
            boolQueryBuilder.filter(rangeQueryBuilder);
        }

        return boolQueryBuilder;
    }



    */
/**
     * 获取站点build 因为微博、微信需要同时限制 站点+作者所以需要，微博、微信、其他站点各一个boolQueryBuilder
     * @param mainWebsiteList 站点名称，微博微信为 站点名称~作者  这样的格式
     * @param queryBuilder    父级 boolQueryBuilder
     * @return
     *//*

    private void getMainWebsiteBuild(List<Object> mainWebsiteList, BoolQueryBuilder queryBuilder) {
        if (CollectionUtils.isEmpty(mainWebsiteList)) {
            return;
        }
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        //站点
        Set<String> websiteSet = new HashSet<>();
        //作者
        Set<String> authorSet = new HashSet<>();
        for (Object website : mainWebsiteList) {
            String str = website + "";
            //微博微信  站点+作者用~ 分割
            if (str.contains("~")) {
                String[] split = str.split("~");
                websiteSet.add(split[0]);
                authorSet.add(split[1]);
            } else {
                websiteSet.add(str);
            }
        }
        TermsQueryBuilder mainWebsite = QueryBuilders.termsQuery("main_website.keyword", websiteSet);
        boolQueryBuilder.must(mainWebsite);
        if (CollectionUtils.isNotEmpty(authorSet)) {
            TermsQueryBuilder author = QueryBuilders.termsQuery("authors", authorSet);
            boolQueryBuilder.must(author);
        }
        queryBuilder.should(boolQueryBuilder);
    }


    */
/**
     * 原生查询
     * @param searchRequest 原生查询对象
     * @param clz           结果数据泛型映射
     * @return
     * @throws Exception
     *//*

    @Override
    public <T extends EsBaseData> EsSearchResponse<T> searchScroll(SearchRequest searchRequest, Class<T> clz, Scroll scroll) throws Exception {
        log.info("query={}", searchRequest.source());
        SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        String scrollId = searchResponse.getScrollId();
        log.debug("response={}", searchResponse);
        //如果请求成功
        RestStatus status = searchResponse.status();
        log.info("请求状态={}", status.getStatus());
        if (status.getStatus() == RestStatus.OK.getStatus()) {
            //获取结果
            SearchHits searchHits = searchResponse.getHits();
            //获取总数
            long totalHits = searchHits.getTotalHits();
            //结果数组
            SearchHit[] hits = searchHits.getHits();
            List<T> retList = this.getRetHitList(hits, clz, searchRequest);
            //遍历搜索命中的数据，直到没有数据(这边最多查2000条)
            while (hits != null && hits.length > 0 && retList.size() < 10) {
                SearchScrollRequest scrollRequest = new SearchScrollRequest(scrollId);
                scrollRequest.scroll(scroll);
                try {
                    searchResponse = restHighLevelClient.scroll(scrollRequest, RequestOptions.DEFAULT);
                } catch (IOException e) {
                    log.error("异常", e);
                }
                scrollId = searchResponse.getScrollId();
                hits = searchResponse.getHits().getHits();
                if (hits != null && hits.length > 0) {
                    retList.addAll(this.getRetHitList(hits, clz, searchRequest));
                }
            }
            //clean scroll
            ClearScrollRequest clearScrollRequest = new ClearScrollRequest();
            clearScrollRequest.addScrollId(scrollId);
            ClearScrollResponse clearScrollResponse = null;
            try {
                clearScrollResponse = restHighLevelClient.clearScroll(clearScrollRequest, RequestOptions.DEFAULT);
            } catch (IOException e) {
                log.error("clear-scroll-error:{}", e);
            }
            return new EsSearchResponse<>(retList, totalHits);
        }
        return null;
    }

    private <T extends EsBaseData> List<T> getRetHitList(SearchHit[] hits, Class<T> clz, SearchRequest searchRequest) {
        List<T> retList = new ArrayList<>();
        for (SearchHit hit : hits) {
            //将Json数据转化为实体对象
            JSONObject jsonObject = JSON.parseObject(hit.getSourceAsString());
            T t = jsonObject.toJavaObject(clz);

            if (t != null) {
                //返回ES三要素（索引、类型、id)
                t.setEsIndexName(hit.getIndex());
                t.setEsTypeName(hit.getType());
                t.setEsId(hit.getId());
                //显示高亮
                if (searchRequest.source().highlighter() != null) {
                    Map<String, List<String>> highMap = new HashMap<>(10);
                    //获取高亮部分
                    Map<String, HighlightField> hmap = hit.getHighlightFields();
                    hmap.forEach((k, v) -> {
                        Text[] texts = v.fragments();
                        List<String> fragments = new ArrayList<>();
                        for (Text text : texts) {
                            String text_str = text.toString().replaceAll("<div>", "")
                                    .replaceAll("</div>", "");
                            fragments.add(text_str);
                        }
                        highMap.put(v.name(), fragments);
                    });
                    //设置高亮数据
                    t.setEsHighlight(highMap);
                }
                //数据转化，由具体类实现
                t.setShowProperties();
                retList.add(t);
            }
        }
        return retList;
    }

    */
/**
     * 排除条件构造
     * @param group
     * @return
     *//*

    @Override
    public String getNotTopicGroup(String group) {
        if (StringUtils.isEmpty(group)) {
            return group;
        }
        String[] split = group.split("\\|");
        String pre = "(\"";
        String aft = "\") OR ";
        String result = "";
        for (String s : split) {
            result += pre + s + aft;
        }
        return result.substring(0, result.length() - 4);
    }

    */
/**
     * 查找index
     * @return前缀
     *//*

    private String[] findIndex(String indexPrefix) {
        GetIndexRequest request = new GetIndexRequest();
        if (StringUtils.isNotEmpty(indexPrefix)) {
            request.indices(indexPrefix + "*");
        }
        String[] indices = null;
        try {
            GetIndexResponse getIndexResponse = this.restHighLevelClient.indices().get(request, RequestOptions.DEFAULT);
            indices = getIndexResponse.getIndices();
        } catch (IOException e) {
            log.error("异常", e);
        }
        return indices;
    }

    */
/**
     * 判断用哪个Alias
     * @param curDateStr
     * @param preDateStr
     * @return
     *//*

    private String getIndexAlias(String curDateStr, String preDateStr) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        // 关闭index拆分
        if (indexSplitUnit.equals("false")) {
            return Constants.ES_INDEX;
        }
        //只需要判断最早要查到的时间，是否在lyr_search 指定范围内就好了
        String alias = Constants.ES_ALL_ALIAS_NAME;
        if (StringUtils.isEmpty(preDateStr)) {
            return alias;
        }
        try {
            Date preDate = sdf.parse(preDateStr);
            Calendar cal = Calendar.getInstance();
            Date curDate = cal.getTime();
            long subDay = (curDate.getTime() - preDate.getTime()) / (1000 * 60 * 60 * 24);
            if (subDay > 80) {
                alias = Constants.ES_ALL_ALIAS_NAME;
                return alias;
            }
            if (indexSplitUnit.equals("week")) {
                //获取开始到结束的周
                int curWeek = cal.get(Calendar.WEEK_OF_YEAR);
                cal.setTime(preDate);
                int preWeek = cal.get(Calendar.WEEK_OF_YEAR);
                int subWeek = curWeek - preWeek;
                if (subWeek > 5) {
                    alias = Constants.ES_ALL_ALIAS_NAME;
                } else if (subWeek >= 1 && subWeek <= 5) {
                    alias = Constants.ES_ALIAS_NAME;
                } else {
                    alias = Constants.ES_NEW_ALIAS_NAME;
                }
            } else {
                //获取开始到结束的月
                int curMonth = cal.get(Calendar.MONTH);
                cal.setTime(preDate);
                int preMonth = cal.get(Calendar.MONTH);
                int subMonth = curMonth - preMonth;
                if (subMonth > 1) {
                    alias = Constants.ES_ALL_ALIAS_NAME;
                } else if (subMonth == 1) {
                    alias = Constants.ES_ALIAS_NAME;
                } else {
                    alias = Constants.ES_NEW_ALIAS_NAME;
                }
            }
        } catch (Exception e) {
            log.error("异常", e);
        }
        return alias;
    }
}
*/
