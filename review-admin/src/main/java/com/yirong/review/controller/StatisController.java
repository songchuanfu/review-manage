package com.yirong.review.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yirong.csp.admin.dao.OrgnizationDao;
import com.yirong.csp.admin.service.IRBACService;
import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.annotation.LoginUser;
import com.yirong.csp.common.entity.LoginAppUser;
import com.yirong.csp.common.entity.Orgnization;
import com.yirong.csp.common.entity.Resource;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.enumeration.CodeEnum;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.service.AbstractAdminService;
import com.yirong.csp.common.service.IUserService;
import com.yirong.csp.common.service.SecurityService;
import com.yirong.csp.common.utils.DateUtils;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.csp.starter.redis.template.RedisRepository;
import com.yirong.review.entity.*;
import com.yirong.review.es.config.EsSearchConfig;
import com.yirong.review.es.model.*;
import com.yirong.review.es.service.IEsService;
import com.yirong.review.service.*;
import com.yirong.review.util.StringUtil;
import com.yirong.review.util.WPDateUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.index.query.*;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author hmq
 * @Company 福建亿榕信息技术有限公司
 * @since 2022/4/15
 */

@Slf4j
@RestController
@RequestMapping("/statis")
public class StatisController {

    @Autowired
    private ITaskManageService taskManageService;
    @Autowired
    private IMakeManageService makeManageService;
    @Autowired
    private AbstractAdminService adminService;
    @Autowired
    private OrgnizationDao orgnizationDao;
    @Autowired
    private IUserService userService;

    @Autowired
    private IMakeBackService makeBackService;
    @Autowired
    private IEsService esService;
//    @Autowired
//    private IRBACService irbacService;

//    @Autowired
//    private RedisRepository redisRepository;

    @Autowired
    private SecurityService securityService;



    @RequestMapping(value = "/getUnitStatisList", method = RequestMethod.GET)
    @CspOperLog(description = "按单位统计", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public PageResult getUnitStatistics(@RequestParam Map<String,Object> params) {
        //查询当前用户信息
//        user = adminService.findByUserName(user.getUserName());
        try {
            //params.put("taskId","f6e87d879c6532f31e425498c73260b2");
            //获取任务总量以及机构表所有单位
            PageResult pageResult = taskManageService.getTotalGroupByUnitId(params);
            List<StatisField> listTotal = pageResult.getData();

            if(!listTotal.isEmpty()){
                String beginTime = MapUtils.getString(params,"beginTime");
                String endTime = MapUtils.getString(params,"endTime");
                DecimalFormat df = new DecimalFormat("0.00");
                String unitIds = "";
                for (StatisField statisField:listTotal){
                    String unitId = statisField.getUnitId();
                    unitIds += unitId + ",";
                    //计算任务完成数=任务总数-未完成任务数
                    Map<String,Object> todo_params = new HashMap<>(1);
                    todo_params.put("unitId",unitId);
                    todo_params.put("backStatus","0");//读取未完成的任务数
                    todo_params.put("beginTime",beginTime);
                    todo_params.put("endTime",endTime);
                    todo_params.put("taskId",MapUtils.getString(params,"taskId"));
                    BoolQueryBuilder boolBuilder = createQueryBuilder(todo_params);
                    EsGroupField model1=new EsGroupField("taskId");
                    model1.setSize(100000);
                    List<EsGroupField> fieldList=new ArrayList<EsGroupField>(1);
                    fieldList.add(model1);
                    EsSearchRequest aggsSearchRequest = EsSearchRequest.builder().queryBuilder(boolBuilder).build();
                    aggsSearchRequest.setIsPage(false);
                    try {
                        List<Map<String, Object>> list = esService.groupBy(aggsSearchRequest, fieldList);
                        int todoCount = list.size();
                        int taskNum = statisField.getTaskNum();
                        int taskDoneNum = statisField.getTaskNum()-todoCount;
                        statisField.setTaskDoneNum(taskDoneNum);//任务完成量
                        double num = taskNum == 0? 0:(double)taskDoneNum/taskNum*100;
                        statisField.setTaskDoneRate(Double.valueOf(df.format(num)));//任务完成率
                    } catch (Exception e) {
                        // TODO Auto-generated catch block
                        log.error("按单位统计按taskId分组查询失败" , e);
                    }
                }

                if (unitIds.endsWith(",")){
                    unitIds = unitIds.substring(0,unitIds.length()-1);
                }

                //获取任务完成人次分组
                Map<String,Object> taskPersonNum_Params = new HashMap<String,Object>();
                taskPersonNum_Params.put("unitId",unitIds);
                taskPersonNum_Params.put("backStatus","1");
                taskPersonNum_Params.put("beginTime",beginTime);
                taskPersonNum_Params.put("endTime",endTime);
                taskPersonNum_Params.put("taskId",MapUtils.getString(params,"taskId"));
                BoolQueryBuilder taskPersonNum_Builder = createQueryBuilder(taskPersonNum_Params);
                EsGroupField taskPersonNum_Model=new EsGroupField("unitId");
                taskPersonNum_Model.setSize(100000);
                List<EsGroupField> taskPersonNum_FieldList=new ArrayList<EsGroupField>(1);
                taskPersonNum_FieldList.add(taskPersonNum_Model);
                EsSearchRequest taskPersonNum_AggsSearchRequest = EsSearchRequest.builder().queryBuilder(taskPersonNum_Builder).build();
                taskPersonNum_AggsSearchRequest.setIsPage(false);
                try {
                    List<Map<String, Object>> taskPersonNum_list = esService.groupBy(taskPersonNum_AggsSearchRequest, taskPersonNum_FieldList);
                    if (!taskPersonNum_list.isEmpty()){
                        for (Map<String, Object> map : taskPersonNum_list){
                            String tmp_unitId = MapUtils.getString(map,"name");//读取ES数据的单位ID
                            if (StringUtil.isNotNullOrEmpty(tmp_unitId)){
                                for (StatisField statisField:listTotal){//遍历总量
                                    if (tmp_unitId.equals(statisField.getUnitId())){
                                        //赋值任务完成人次
                                        statisField.setTaskPersonNum(MapUtils.getInteger(map,"count"));
                                        break;
                                    }
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    // TODO Auto-generated catch block
                    log.error("按单位统计获取任务完成人次分组查询失败" , e);
                }
                //获取任务未完成人次分组
                taskPersonNum_Params.put("backStatus","0");
                BoolQueryBuilder taskPersonNum_Builder_no = createQueryBuilder(taskPersonNum_Params);
                EsSearchRequest taskPersonNum_AggsSearchRequest_no = EsSearchRequest.builder().queryBuilder(taskPersonNum_Builder_no).build();
                taskPersonNum_AggsSearchRequest_no.setIsPage(false);
                try {
                    List<Map<String, Object>> taskPersonNum_list_no = esService.groupBy(taskPersonNum_AggsSearchRequest_no, taskPersonNum_FieldList);
                    if (!taskPersonNum_list_no.isEmpty()){
                        for (Map<String, Object> map : taskPersonNum_list_no){
                            String tmp_unitId = MapUtils.getString(map,"name");//读取ES数据的单位ID
                            if (StringUtil.isNotNullOrEmpty(tmp_unitId)){
                                for (StatisField statisField:listTotal){//遍历总量
                                    if (tmp_unitId.equals(statisField.getUnitId())){
                                        //赋值任务完成人次
                                        statisField.setTaskPersonNoNum(MapUtils.getInteger(map,"count"));
                                        break;
                                    }
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    // TODO Auto-generated catch block
                    log.error("按单位统计获取任务未完成人次分组查询失败" , e);
                }


                //获取网评制作完成次数
                Map<String,Object> make_params = new HashMap<>();
                make_params.put("unitId",unitIds.split(","));
                make_params.put("beginTime",beginTime);
                make_params.put("endTime",endTime);
                List<StatisField> make_list = makeBackService.getMakeGroupByUnitId(make_params);
                if (!make_list.isEmpty()){
                    for (StatisField tmp : make_list){
                        String tmp_unitId = tmp.getUnitId();
                        if (StringUtil.isNotNullOrEmpty(tmp_unitId)){
                            for (StatisField statisField:listTotal){//遍历总量
                                if (tmp_unitId.equals(statisField.getUnitId())){
                                    //赋值网评制作完成次数
                                    statisField.setMakePersonNum(tmp.getMakePersonNum());
                                    break;
                                }
                            }
                        }
                    }
                }
            }

            return pageResult;
        } catch (Exception e) {
            log.error("查询异常", e);
            return PageResult.failed("查询异常");
        }
    }

    @RequestMapping(value = "/getPersonStatisList", method = RequestMethod.GET)
    @CspOperLog(description = "按个人统计", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public PageResult getPersonStatisList(@RequestParam Map<String,Object> params) {
        //查询当前用户信息
//        user = adminService.findByUserName(user.getUserName());
        try {
            //获取任务总量以及机构表所有单位

            String beginTime = MapUtils.getString(params,"beginTime");
            String endTime = MapUtils.getString(params,"endTime");
            DecimalFormat df = new DecimalFormat("0.00");
            String userIds = "";

            List<StatisField> dataList = new ArrayList<>();
//                String unitId = statisField.getUnitId();
//                unitIds += unitId + ",";
                //计算任务完成数=任务总数-未完成任务数
                Map<String,Object> todo_params = new HashMap<>(1);
                if (StringUtil.isNotNullOrEmpty(MapUtils.getString(params,"unitId"))){
                    todo_params.put("unitId",MapUtils.getString(params,"unitId"));
                }
                if (StringUtil.isNotNullOrEmpty(MapUtils.getString(params,"userName"))){
                    todo_params.put("userName",MapUtils.getString(params,"userName"));
                }

                if (StringUtil.isNotNullOrEmpty(MapUtils.getString(params,"taskId"))){
                    todo_params.put("taskId",MapUtils.getString(params,"taskId"));
                }

//                todo_params.put("backStatus","0");//读取未完成的任务数
                todo_params.put("beginTime",beginTime);
                todo_params.put("endTime",endTime);
                BoolQueryBuilder boolBuilder = createQueryBuilder(todo_params);
                EsGroupField model1=new EsGroupField("userId");
                model1.setSize(MapUtils.getInteger(params,"limit"));
                List<EsGroupField> fieldList=new ArrayList<EsGroupField>(1);
                fieldList.add(model1);
                EsSearchRequest aggsSearchRequest = EsSearchRequest.builder().queryBuilder(boolBuilder).build();
                aggsSearchRequest.setCurPage(MapUtils.getInteger(params,"page"));
                aggsSearchRequest.setPageSize(MapUtils.getInteger(params,"limit"));
                Long totleCount = 0L;
                try {
                    List<Map<String, Object>> list = esService.groupByWithTotal(aggsSearchRequest, fieldList);
                    if (!list.isEmpty()){
                        for (Map tmpMap : list){
                            if ("groupCount".equals(MapUtils.getString(tmpMap,"name"))){
                                totleCount = MapUtils.getLong(tmpMap,"count");
                                continue;
                            }
                            StatisField statisField = new StatisField();
                            String userId = MapUtils.getString(tmpMap,"name");//用户ID
                            statisField.setUserId(userId);
                            userIds += userId +",";
                            Integer taskNum = MapUtils.getInteger(tmpMap,"count");//任务接收量
                            statisField.setTaskNum(taskNum);
                            Orgnization orgEntity = orgnizationDao.findOrgByUserId(userId);
                            String deptName =orgEntity.getName();//部门名称
                            statisField.setDeptName(deptName);
                            String unitName = orgEntity.getCompanyName();//单位名称
                            statisField.setUnitName(unitName);
                            String unitId = orgEntity.getCompanyId();//单位id
                            statisField.setUnitId(unitId);
                            User tmpUser = userService.getById(userId);
                            String userName = tmpUser.getFullName();//用户名称
                            statisField.setUserName(userName);

                            dataList.add(statisField);
                        }
                    }
                } catch (Exception e) {
                    // TODO Auto-generated catch block
                    log.error("按个人统计按userId分组查询失败" , e);
                }


            if (userIds.endsWith(",")){
                userIds = userIds.substring(0,userIds.length()-1);
            }

            //获取任务完成人次分组
            Map<String,Object> taskPersonNum_Params = new HashMap<String,Object>();
            taskPersonNum_Params.put("userId",userIds);
            taskPersonNum_Params.put("backStatus","1");
            taskPersonNum_Params.put("beginTime",beginTime);
            taskPersonNum_Params.put("endTime",endTime);
            BoolQueryBuilder taskPersonNum_Builder = createQueryBuilder(taskPersonNum_Params);
            EsGroupField taskPersonNum_Model=new EsGroupField("userId");
            taskPersonNum_Model.setSize(100000);
            List<EsGroupField> taskPersonNum_FieldList=new ArrayList<EsGroupField>(1);
            taskPersonNum_FieldList.add(taskPersonNum_Model);
            EsSearchRequest taskPersonNum_AggsSearchRequest = EsSearchRequest.builder().queryBuilder(taskPersonNum_Builder).build();
            taskPersonNum_AggsSearchRequest.setIsPage(false);
            try {
                List<Map<String, Object>> taskPersonNum_list = esService.groupBy(taskPersonNum_AggsSearchRequest, taskPersonNum_FieldList);
                if (!taskPersonNum_list.isEmpty()){
                    for (Map<String, Object> map : taskPersonNum_list){
                        String tmp_userId = MapUtils.getString(map,"name");//读取ES数据的单位ID
                        if (StringUtil.isNotNullOrEmpty(tmp_userId)){
                            for (StatisField statisField:dataList){//遍历总量
                                if (tmp_userId.equals(statisField.getUserId())){
                                    //赋值任务完成人次
                                    statisField.setTaskPersonNum(MapUtils.getInteger(map,"count"));

                                    double num = statisField.getTaskNum() == 0? 0:(double)statisField.getTaskPersonNum()/statisField.getTaskNum()*100;
                                    statisField.setTaskDoneRate(Double.valueOf(df.format(num)));//任务完成率
                                    break;
                                }

                            }
                        }
                    }
                }
            } catch (Exception e) {
                // TODO Auto-generated catch block
                log.error("按个人统计获取任务完成人次分组查询失败" , e);
            }

            //获取网评制作完成次数
            Map<String,Object> make_params = new HashMap<>();
            make_params.put("userId",userIds.split(","));
            make_params.put("beginTime",beginTime);
            make_params.put("endTime",endTime);
            List<StatisField> make_list = makeBackService.getMakeGroupByUserId(make_params);
            if (!make_list.isEmpty()){
                for (StatisField tmp : make_list){
                    String tmp_userId = tmp.getUserId();
                    if (StringUtil.isNotNullOrEmpty(tmp_userId)){
                        for (StatisField statisField:dataList){//遍历总量
                            if (tmp_userId.equals(statisField.getUserId())){
                                //赋值网评制作完成次数
                                statisField.setMakePersonNum(tmp.getMakePersonNum());
                                break;
                            }
                        }
                    }
                }
            }

            return PageResult.<StatisField>builder().data(dataList).code(0).count(totleCount).build();
        } catch (Exception e) {
            log.error("查询异常", e);
            return PageResult.failed("查询异常");
        }
    }

    /**
     * 构建查询条件
     * @param
     * @return
     */
    private BoolQueryBuilder createQueryBuilder(Map<String,Object> params) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        if(params!=null) {
            //单位id
            if(StringUtil.isNotNullOrEmpty(MapUtils.getString(params,"unitId"))) {
                String tem=MapUtils.getString(params,"unitId");
//                if(tem.indexOf("全部")!=-1) {
//                    tem=tem.replace("全部,", "");
//                }
                tem=tem.replace(",", " OR ");
                StringBuilder queryString = new StringBuilder("(" + tem + ")");
                QueryStringQueryBuilder queryStringQueryBuilder = QueryBuilders.queryStringQuery(queryString.toString());
                queryStringQueryBuilder.field("unitId");
                boolQueryBuilder.must(queryStringQueryBuilder);
            }
            //用户id
            if(StringUtil.isNotNullOrEmpty(MapUtils.getString(params,"userId"))) {
                String tem=MapUtils.getString(params,"userId");
//                if(tem.indexOf("全部")!=-1) {
//                    tem=tem.replace("全部,", "");
//                }
                tem=tem.replace(",", " OR ");
                StringBuilder queryString = new StringBuilder("(" + tem + ")");
                QueryStringQueryBuilder queryStringQueryBuilder = QueryBuilders.queryStringQuery(queryString.toString());
                queryStringQueryBuilder.field("userId");
                boolQueryBuilder.must(queryStringQueryBuilder);
            }

            if (StringUtils.isNotEmpty(MapUtils.getString(params,"userName"))) {
                TermQueryBuilder termQueryBuilder = QueryBuilders.termQuery("userName", MapUtils.getString(params,"userName"));
                boolQueryBuilder.must(termQueryBuilder);
            }

            if (StringUtils.isNotEmpty(MapUtils.getString(params,"taskId"))) {
                TermQueryBuilder termQueryBuilder = QueryBuilders.termQuery("taskId", MapUtils.getString(params,"taskId"));
                boolQueryBuilder.must(termQueryBuilder);
            }

            if (StringUtils.isNotEmpty(MapUtils.getString(params,"delFlag"))) {
                TermQueryBuilder termQueryBuilder = QueryBuilders.termQuery("delFlag", MapUtils.getString(params,"delFlag"));
                boolQueryBuilder.must(termQueryBuilder);
            }

            //时间范围
            if (MapUtils.getString(params,"beginTime") != null && MapUtils.getString(params,"endTime") != null) {
                String preDateStr = MapUtils.getString(params,"beginTime");
                String curDateStr = MapUtils.getString(params,"endTime");
                RangeQueryBuilder rangeQueryBuilder = QueryBuilders.rangeQuery("publishTime").gte(preDateStr).lte(curDateStr);
                boolQueryBuilder.filter(rangeQueryBuilder);
            }
            if (StringUtil.isNotNullOrEmpty(MapUtils.getString(params,"backStatus"))) {
                TermQueryBuilder termQueryBuilder = QueryBuilders.termQuery("backStatus", MapUtils.getString(params,"backStatus"));
                boolQueryBuilder.must(termQueryBuilder);
            }
            //关键词
            if(StringUtil.isNotNullOrEmpty(MapUtils.getString(params,"keyWord"))) {
                String[] keys=MapUtils.getString(params,"keyWord").split(";");
                StringBuilder queryString = null;
                for (String s : keys) {
                    s=s.replace(",", " OR ");
                    if(queryString==null) {
                        queryString=new StringBuilder("("+s+")");
                    }else {
                        queryString.append(" AND ").append("("+s+")");

                    }
                }
                //构造Must的QueryString
                QueryStringQueryBuilder queryStringQueryBuilder = QueryBuilders.queryStringQuery(queryString.toString());
//                if(StringUtil.isNotNullOrEmpty(eventEntity.getLocation())) {
//                    String[] temp=eventEntity.getLocation().split(",");
//                    if(temp.length==2) {
//                        Map<String, Float> fields = new HashMap<String, Float>(2);
////                		fields.put(Constants.ES.TITLE, 0.1f);
////                		fields.put(Constants.ES.CONTENT, 0.2f);
//                        fields.put(Constants.ES.TITLE, 1f);
////                        fields.put(Constants.ES.CONTENT, 1f);
//                        queryStringQueryBuilder.fields(fields);
//                    }else {
//                        if("1".endsWith(temp[0])) {
//                            queryStringQueryBuilder.field(Constants.ES.TITLE);
//                        }else {
//                            queryStringQueryBuilder.field(Constants.ES.CONTENT);
//                        }
//                    }
//                }
                queryStringQueryBuilder.field("title");
                //
                queryStringQueryBuilder.defaultOperator(Operator.AND);
                queryStringQueryBuilder.type(MultiMatchQueryBuilder.Type.PHRASE);
                //
                boolQueryBuilder.must(queryStringQueryBuilder);
            }
            //排除关键词
//            if(StringUtil.isNotNullOrEmpty(eventEntity.getOutKeyword())) {
//                String outkeys=eventEntity.getOutKeyword().replace(";", ",").replace(",", " OR ");
//                QueryStringQueryBuilder queryStringQueryBuilder = QueryBuilders.queryStringQuery(outkeys.toString());
//                if(StringUtil.isNotNullOrEmpty(eventEntity.getLocation())) {
//                    String[] temp=eventEntity.getLocation().split(",");
//                    if(temp.length==2) {
//                        Map<String, Float> fields = new HashMap<String, Float>(2);
//                        fields.put(Constants.ES.TITLE, 0.1f);
//                        fields.put(Constants.ES.CONTENT, 0.2f);
//                        queryStringQueryBuilder.fields(fields);
//                    }else {
//                        if("1".endsWith(temp[0])) {
//                            queryStringQueryBuilder.field(Constants.ES.TITLE);
//                        }else {
//                            queryStringQueryBuilder.field(Constants.ES.CONTENT);
//                        }
//                    }
//                }
//                boolQueryBuilder.mustNot(queryStringQueryBuilder);
//            }
        }
        return boolQueryBuilder;
    }

    @RequestMapping(value = "/getRwqkGroupByExecuteStatus", method = RequestMethod.GET)
    @CspOperLog(description = "统计分析-任务情况统计", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result getRwqkGroupByExecuteStatus() {
        //查询当前用户信息
//        user = adminService.findByUserName(user.getUserName());
        try {
            List<StatisField> list = taskManageService.getRwqkGroupByExecuteStatus();
            return Result.succeedWith(list,0,"查询成功");
        } catch (Exception e) {
            log.error("查询异常", e);
            return Result.failed("查询异常");
        }
    }

    @RequestMapping(value = "/getRwzlGroupByDemand", method = RequestMethod.GET)
    @CspOperLog(description = "统计分析-任务总量", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result getRwzlGroupBydemand(@RequestParam Map<String,Object> params) {
        try {
            EsSearchRequest.EsSearchRequestBuilder searchRequestBuilder = EsSearchRequest.builder();
            //bool的子句
            EsRequestModel model = new EsRequestModel();
            model.setPage(1);
            model.setLimit(1);
            model.setDelFlag("0");
            model.setDemandName("转发");
            String taskId = MapUtils.getString(params,"taskId");
            String backStatus = MapUtils.getString(params,"backStatus");
            model.setTaskId(StringUtil.isNotNullOrEmpty(taskId)? taskId:"");
            model.setBackStatus(StringUtil.isNotNullOrEmpty(backStatus)? backStatus:"");
            BoolQueryBuilder boolQueryBuilder = esService.createQueryBuilder(model);
            //设置页码及每页显示条数
            searchRequestBuilder.curPage(model.getPage()).pageSize(model.getLimit());
            EsSearchRequest searchRequest = searchRequestBuilder.queryBuilder(boolQueryBuilder).build();
            searchRequest.setIndexName(StringUtils.isBlank(model.getIndexAlias())? EsSearchConfig.indexName : model.getIndexAlias());
            EsSearchResponse response = esService.search(searchRequest, EsArticleData.class);
            long zf_count = response.getCount();

            model.setDemandName("分享");
            BoolQueryBuilder boolQueryBuilder_fx = esService.createQueryBuilder(model);
            //设置页码及每页显示条数
            searchRequestBuilder.curPage(model.getPage()).pageSize(model.getLimit());
            EsSearchRequest searchRequest_fx = searchRequestBuilder.queryBuilder(boolQueryBuilder_fx).build();
            searchRequest_fx.setIndexName(StringUtils.isBlank(model.getIndexAlias())? EsSearchConfig.indexName : model.getIndexAlias());
            EsSearchResponse response_fx = esService.search(searchRequest_fx, EsArticleData.class);
            long fx_count = response_fx.getCount();

            model.setDemandName("点赞");
            BoolQueryBuilder boolQueryBuilder_dz = esService.createQueryBuilder(model);
            //设置页码及每页显示条数
            searchRequestBuilder.curPage(model.getPage()).pageSize(model.getLimit());
            EsSearchRequest searchRequest_dz = searchRequestBuilder.queryBuilder(boolQueryBuilder_dz).build();
            searchRequest_dz.setIndexName(StringUtils.isBlank(model.getIndexAlias())? EsSearchConfig.indexName : model.getIndexAlias());
            EsSearchResponse response_dz = esService.search(searchRequest_dz, EsArticleData.class);
            long dz_count = response_dz.getCount();

            model.setDemandName("评论");
            BoolQueryBuilder boolQueryBuilder_pl = esService.createQueryBuilder(model);
            //设置页码及每页显示条数
            searchRequestBuilder.curPage(model.getPage()).pageSize(model.getLimit());
            EsSearchRequest searchRequest_pl = searchRequestBuilder.queryBuilder(boolQueryBuilder_pl).build();
            searchRequest_pl.setIndexName(StringUtils.isBlank(model.getIndexAlias())? EsSearchConfig.indexName : model.getIndexAlias());
            EsSearchResponse response_pl = esService.search(searchRequest_pl, EsArticleData.class);
            long pl_count = response_pl.getCount();
//            System.out.println("点赞数量="+dz_count);
//            System.out.println("分享数量="+fx_count);
//            System.out.println("评论数量="+pl_count);
//            System.out.println("转发数量="+zf_count);

            List<Map<String,Object>> list = new ArrayList<>();
            Map<String,Object> map_dz = new HashMap<>();
            map_dz.put("name","点赞");
            map_dz.put("value",dz_count);
            list.add(map_dz);
            Map<String,Object> map_fx = new HashMap<>();
            map_fx.put("name","分享");
            map_fx.put("value",fx_count);
            list.add(map_fx);
            Map<String,Object> map_pl = new HashMap<>();
            map_pl.put("name","评论");
            map_pl.put("value",pl_count);
            list.add(map_pl);
            Map<String,Object> map_zf = new HashMap<>();
            map_zf.put("name","转发");
            map_zf.put("value",zf_count);
            list.add(map_zf);

            return Result.succeedWith(list,0,"查询成功");
        } catch (Exception e) {
            log.error("查询异常", e);
            return Result.failed("查询异常");
        }
    }


    @ApiOperation(value = "首页-最新待办/已办", notes = "")
    @RequestMapping(value = "/getHomepageNewData", method = RequestMethod.GET)
    @CspOperLog(description = "首页-最新待办/已办", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public PageResult getHomepageNewData(@RequestParam Map<String,Object> params, HttpServletRequest request) {
        //查询当前用户信息
        LoginAppUser user = securityService.getCurrentUser();
        try {
            List userFlags = getResUserFlags(request,user);//当前用户标志 1:网评任务发布人 2:网评任务办理人 3：制作任务发布人 4：制作任务处理人

            int page_int =MapUtils.getInteger(params,"page");
            long page_long =MapUtils.getLong(params,"page");
            int limit_int =MapUtils.getInteger(params,"limit");
            long limit_long =MapUtils.getLong(params,"limit");
            String status = MapUtils.getString(params,"status");
            status = StringUtil.isNotNullOrEmpty(status)?status:"0";
            long total=0;
            List<HomePageField> resultList = new ArrayList<>();
//=================================加载网评任务发布数据==========================================
            if (userFlags.contains("1")){
                params.put("publishStatus",status);
                params.put("page",page_long);
                params.put("limit",limit_long);
                PageResult taskResult = taskManageService.findTaskManageList(params, user);
                if (!taskResult.getData().isEmpty()){
                    List<TaskManage> tmplist = taskResult.getData();
                    for (TaskManage taskManage:tmplist){
                        HomePageField homePageField = new HomePageField();
                        homePageField.setDataType("1");
                        homePageField.setDataId(taskManage.getId());
                        homePageField.setTitle(taskManage.getTitle());
                        homePageField.setDemandName(taskManage.getDemandName());
                        homePageField.setDataTime(DateUtils.formatDateTime(taskManage.getCreateTime()));
                        resultList.add(homePageField);
                    }
                    total = total + taskResult.getCount();
                }
            }
//================================================================================================

//===========================加载网评任务反馈数据==========================================
            if (userFlags.contains("2")){
                EsSearchRequest.EsSearchRequestBuilder searchRequestBuilder = EsSearchRequest.builder();
                //bool的子句
                EsRequestModel model = new EsRequestModel();
                model.setUserId(user.getId());
                model.setPage(page_int);
                model.setLimit(limit_int);
                model.setBackStatus(status);
//            model.setGtEndTime(MapUtils.getString(params,"gtEndTime"));
//            String backStatus = MapUtils.getString(params,"backStatus");
//            if (StringUtil.isNotNullOrEmpty(backStatus)){
//                model.setBackStatus(backStatus);
//            }
//
//            String curWeek = MapUtils.getString(params,"curWeek");
//            if (StringUtil.isNotNullOrEmpty(curWeek)){
//                LocalDate date = LocalDate.now();
//                model.setBeginTimestr(WPDateUtil.getStartOrEndDayOfWeek(date,true));
//                model.setEndTimestr(WPDateUtil.getStartOrEndDayOfWeek(date,false));
//            }
                BoolQueryBuilder boolQueryBuilder = esService.createQueryBuilder(model);
                //设置页码及每页显示条数
                searchRequestBuilder.curPage(model.getPage()).pageSize(model.getLimit());
                //添加排序
                EsSort esSort = new EsSort("publishTime", SortOrder.DESC);
                //searchRequestBuilder.esSort(esSort);

                EsSearchRequest searchRequest = searchRequestBuilder.queryBuilder(boolQueryBuilder).build();
                searchRequest.setIndexName(StringUtils.isBlank(model.getIndexAlias())? EsSearchConfig.indexName : model.getIndexAlias());
                EsSearchResponse response = esService.search(searchRequest, EsArticleData.class);
                if (!response.getList().isEmpty()){
                    List<EsArticleData> tmplist = response.getList();
                    for (EsArticleData entity:tmplist){
                        HomePageField homePageField = new HomePageField();
                        homePageField.setDataType("2");
                        homePageField.setDataId(entity.getTaskId());
                        homePageField.setTitle(entity.getTitle());
                        homePageField.setDemandName(entity.getDemandName());
                        homePageField.setDataTime(StringUtil.isNotNullOrEmpty(entity.getPublishTime())?entity.getPublishTime():"");
                        resultList.add(homePageField);
                    }
                    total = total + response.getCount();
                }
            }
//========================================================================================================

//====================================加载制作任务发布数据==========================================
            if (userFlags.contains("3")){
                params.put("publishStatus",status);
                params.put("page",page_long);
                params.put("limit",limit_long);
                PageResult makeResult = makeManageService.findMakeManageList(params, user);
                if (!makeResult.getData().isEmpty()){
                    List<MakeManage> tmplist = makeResult.getData();
                    for (MakeManage entity:tmplist){
                        HomePageField homePageField = new HomePageField();
                        homePageField.setDataType("3");
                        homePageField.setDataId(entity.getId());
                        homePageField.setTitle(entity.getTitle());
                        homePageField.setDemandName(entity.getReportRequireName());
                        homePageField.setDataTime(DateUtils.formatDateTime(entity.getCreateTime()));
                        resultList.add(homePageField);
                    }
                    total = total + makeResult.getCount();
                }
            }
//==================================================================================================

//=================================加载制作任务反馈数据==========================================
            if (userFlags.contains("4")){
                params.put("backStatus",status);
                params.put("page",page_long);
                params.put("limit",limit_long);
                PageResult makeBackResult = makeBackService.findMakeBackList(params, user);
                if (!makeBackResult.getData().isEmpty()){
                    List<MakeManage> tmplist = makeBackResult.getData();
                    for (MakeManage entity:tmplist){
                        HomePageField homePageField = new HomePageField();
                        homePageField.setDataType("4");
                        homePageField.setDataId(entity.getId());
                        homePageField.setTitle(entity.getTitle());
                        homePageField.setDemandName(entity.getReportRequireName());
                        homePageField.setDataTime(DateUtils.formatDateTime(entity.getPublishTime()));
                        resultList.add(homePageField);
                    }
                    total = total + makeBackResult.getCount();
                }
            }
//===============================================================================================

            resultList = resultList.stream().sorted(
                    Comparator.comparing(HomePageField::getDataTime).reversed()
//                            .thenComparing(MediumManuscriptSubmission :: getMediumTypeSort2)
            ).collect(Collectors.toList());

            List<HomePageField> newResultList = new ArrayList<>();
            if (resultList.size()>limit_int){
                newResultList = resultList.subList(0,limit_int);
            }else{
                newResultList = resultList;
            }

            return PageResult.<HomePageField>builder().count(total).data(newResultList).build();
        } catch (Exception e) {
            log.error("查询异常", e);
            return PageResult.failed("查询异常");
        }
    }


    @RequestMapping(value = "/getHomeTodo", method = RequestMethod.GET)
    @CspOperLog(description = "首页-任务统计-当前进行中", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result getHomeTodo(HttpServletRequest request) {
        //查询当前用户信息
        LoginAppUser user = securityService.getCurrentUser();
        try {
            List userFlags = getResUserFlags(request,user);//当前用户标志 1:网评任务发布人 2:网评任务办理人 3：制作任务发布人 4：制作任务处理人
            int total = 0;
            if (userFlags.contains("1")){
                Map<String,Object> params = new HashMap<>();
                params.put("page",1);
                params.put("limit",1);
                params.put("publishStatus","1");
                params.put("gtEndTime",DateUtils.formatDateTime(new Date()));
                PageResult pageResult = taskManageService.findTaskManageList(params,user);
                total += pageResult.getCount();
            }else if (userFlags.contains("2")){
                EsSearchRequest.EsSearchRequestBuilder searchRequestBuilder = EsSearchRequest.builder();
                //bool的子句
                EsRequestModel model = new EsRequestModel();
                model.setUserId(user.getId());
                model.setPage(1);
                model.setLimit(1);
                model.setGtEndTime(DateUtils.formatDate(new Date()));

                BoolQueryBuilder boolQueryBuilder = esService.createQueryBuilder(model);

                //设置页码及每页显示条数
                searchRequestBuilder.curPage(model.getPage()).pageSize(model.getLimit());
                //添加排序
                EsSort esSort = new EsSort("publishTime", SortOrder.DESC);
                //searchRequestBuilder.esSort(esSort);

                EsSearchRequest searchRequest = searchRequestBuilder.queryBuilder(boolQueryBuilder).build();
                searchRequest.setIndexName(StringUtils.isBlank(model.getIndexAlias())? EsSearchConfig.indexName : model.getIndexAlias());
                EsSearchResponse response = esService.search(searchRequest, EsArticleData.class);
                total += response.getCount();
            }

            if (userFlags.contains("3")){
                Map<String,Object> params = new HashMap<>();
                params.put("page",1);
                params.put("limit",1);
                params.put("publishStatus","1");
                params.put("gtEndTime",DateUtils.formatDateTime(new Date()));
                PageResult pageResult = makeManageService.findMakeManageList(params,user);
                total += pageResult.getCount();
            }else if (userFlags.contains("4")){
                Map<String,Object> params = new HashMap<>();
                params.put("page",1);
                params.put("limit",1);
                params.put("gtEndTime",DateUtils.formatDateTime(new Date()));
                PageResult pageResult = makeBackService.findMakeBackList(params,user);
                total += pageResult.getCount();
            }

            return Result.succeedWith(total,0,"查询成功");
        } catch (Exception e) {
            log.error("查询异常", e);
            return Result.failed("查询异常");
        }
    }

    @RequestMapping(value = "/getAllDoneBack", method = RequestMethod.GET)
    @CspOperLog(description = "首页-任务统计-累计办理", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result getAllDoneBack(HttpServletRequest request) {
        //查询当前用户信息
        LoginAppUser user = securityService.getCurrentUser();
        try {
            long total=0;
//===========================加载网评任务反馈数据==========================================
            EsSearchRequest.EsSearchRequestBuilder searchRequestBuilder = EsSearchRequest.builder();
            //bool的子句
            EsRequestModel model = new EsRequestModel();
            model.setUserId(user.getId());
            model.setPage(1);
            model.setLimit(1);
            model.setBackStatus("1");
            BoolQueryBuilder boolQueryBuilder = esService.createQueryBuilder(model);
            //设置页码及每页显示条数
            searchRequestBuilder.curPage(model.getPage()).pageSize(model.getLimit());
            //添加排序
            EsSort esSort = new EsSort("publishTime", SortOrder.DESC);
            //searchRequestBuilder.esSort(esSort);

            EsSearchRequest searchRequest = searchRequestBuilder.queryBuilder(boolQueryBuilder).build();
            searchRequest.setIndexName(StringUtils.isBlank(model.getIndexAlias())? EsSearchConfig.indexName : model.getIndexAlias());
            EsSearchResponse response = esService.search(searchRequest, EsArticleData.class);
             total = total + response.getCount();
//========================================================================================================


//=================================加载制作任务反馈数据==========================================
            Map params = new HashMap();
            params.put("backStatus","1");
            params.put("page",1);
            params.put("limit",1);
            PageResult makeBackResult = makeBackService.findMakeBackList(params, user);
            total = total + makeBackResult.getCount();
//===============================================================================================

            return Result.succeedWith(total,0,"查询成功");
        } catch (Exception e) {
            log.error("查询异常", e);
            return Result.failed("查询异常");
        }
    }

    @RequestMapping(value = "/getCurWeekDoneBack", method = RequestMethod.GET)
    @CspOperLog(description = "首页-任务统计-本周办理", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result getCurWeekDoneBack(HttpServletRequest request) {
        //查询当前用户信息
        LoginAppUser user = securityService.getCurrentUser();
        try {
            long total=0;
//===========================加载网评任务反馈数据==========================================
            LocalDate date = LocalDate.now();
            EsSearchRequest.EsSearchRequestBuilder searchRequestBuilder = EsSearchRequest.builder();
            //bool的子句
            EsRequestModel model = new EsRequestModel();
            model.setUserId(user.getId());
            model.setPage(1);
            model.setLimit(1);
            model.setBackStatus("1");
            model.setBeginTimestr(WPDateUtil.getStartOrEndDayOfWeek(date,true));
            model.setEndTimestr(WPDateUtil.getStartOrEndDayOfWeek(date,false));
            BoolQueryBuilder boolQueryBuilder = esService.createQueryBuilder(model);
            //设置页码及每页显示条数
            searchRequestBuilder.curPage(model.getPage()).pageSize(model.getLimit());
            //添加排序
            EsSort esSort = new EsSort("publishTime", SortOrder.DESC);
            //searchRequestBuilder.esSort(esSort);

            EsSearchRequest searchRequest = searchRequestBuilder.queryBuilder(boolQueryBuilder).build();
            searchRequest.setIndexName(StringUtils.isBlank(model.getIndexAlias())? EsSearchConfig.indexName : model.getIndexAlias());
            EsSearchResponse response = esService.search(searchRequest, EsArticleData.class);
            total = total + response.getCount();
//========================================================================================================

//=================================加载制作任务反馈数据==========================================
            Map params = new HashMap();
            params.put("backStatus","1");
            params.put("page",1);
            params.put("limit",1);
            params.put("beginTimeStr",WPDateUtil.getStartOrEndDayOfWeek(date,true));
            params.put("endTimeStr",WPDateUtil.getStartOrEndDayOfWeek(date,false));
            PageResult makeBackResult = makeBackService.findMakeBackList(params, user);
            total = total + makeBackResult.getCount();
//===============================================================================================

            return Result.succeedWith(total,0,"查询成功");
        } catch (Exception e) {
            log.error("查询异常", e);
            return Result.failed("查询异常");
        }
    }


    @RequestMapping(value = "/getAllPublish", method = RequestMethod.GET)
    @CspOperLog(description = "首页-任务统计-累计发布", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result getAllPublish(HttpServletRequest request) {
        //查询当前用户信息
        LoginAppUser user = securityService.getCurrentUser();
        try {
            long total=0;
            Map params = new HashMap();
            params.put("publishStatus","1");
            params.put("page",1);
            params.put("limit",1);
//=================================加载网评任务发布数据==========================================
            PageResult taskResult = taskManageService.findTaskManageList(params, user);
            total = total + taskResult.getCount();
//================================================================================================


//====================================加载制作任务发布数据==========================================
            PageResult makeResult = makeManageService.findMakeManageList(params, user);
            total = total + makeResult.getCount();
//==================================================================================================
            return Result.succeedWith(total,0,"查询成功");
        } catch (Exception e) {
            log.error("查询异常", e);
            return Result.failed("查询异常");
        }
    }

    @RequestMapping(value = "/getCurWeekPublish", method = RequestMethod.GET)
    @CspOperLog(description = "首页-任务统计-本周发布", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result getCurWeekPublish(HttpServletRequest request) {
        //查询当前用户信息
        LoginAppUser user = securityService.getCurrentUser();
        try {
            long total=0;
            LocalDate date = LocalDate.now();
            Map params = new HashMap();
            params.put("publishStatus","1");
            params.put("page",1);
            params.put("limit",1);
            params.put("publishBeginTime",WPDateUtil.getStartOrEndDayOfWeek(date,true));
            params.put("publishEndTime",WPDateUtil.getStartOrEndDayOfWeek(date,false));
//=================================加载网评任务发布数据==========================================
            PageResult taskResult = taskManageService.findTaskManageList(params, user);
            total = total + taskResult.getCount();
//================================================================================================


//====================================加载制作任务发布数据==========================================
            PageResult makeResult = makeManageService.findMakeManageList(params, user);
            total = total + makeResult.getCount();
//==================================================================================================
            return Result.succeedWith(total,0,"查询成功");
        } catch (Exception e) {
            log.error("查询异常", e);
            return Result.failed("查询异常");
        }
    }


    @ApiOperation(value = "首页-更多-最新待办/已办", notes = "")
    @RequestMapping(value = "/getHomeMoreTodo", method = RequestMethod.GET)
    @CspOperLog(description = "首页-更多-最新待办/已办", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public PageResult getHomeMoreTodo(@RequestParam Map<String,Object> params, HttpServletRequest request) {
        //查询当前用户信息
        LoginAppUser user = securityService.getCurrentUser();
        try {
            List userFlags = getResUserFlags(request,user);//当前用户标志 1:网评任务发布人 2:网评任务办理人 3：制作任务发布人 4：制作任务处理人
            String title = MapUtils.getString(params,"title");
            //按照目前的逻辑一个用户不会同时是发布人和办理人，所以当前api设计为每次请求只会读取（网评任务发布、网评任务办理、制作任务发布、制作任务处理）其中一种数据返回
            int page_int =MapUtils.getInteger(params,"page");
            long page_long =MapUtils.getLong(params,"page");
            int limit_int =MapUtils.getInteger(params,"limit");
            long limit_long =MapUtils.getLong(params,"limit");
            String opeStatus = MapUtils.getString(params,"opeStatus");//查询类型 0：网评待办 1：制作待办
            opeStatus = StringUtil.isNotNullOrEmpty(opeStatus)?opeStatus:"0";
            String status = "0";

            long total=0;
            List<HomePageField> resultList = new ArrayList<>();
//=================================加载网评任务发布数据==========================================
            if (opeStatus.equals("0") && userFlags.contains("1")){
                params.put("publishStatus",status);
                params.put("page",page_long);
                params.put("limit",limit_long);
                params.put("title",title);
                PageResult taskResult = taskManageService.findTaskManageList(params, user);
                if (!taskResult.getData().isEmpty()){
                    List<TaskManage> tmplist = taskResult.getData();
                    for (TaskManage taskManage:tmplist){
                        HomePageField homePageField = new HomePageField();
                        homePageField.setDataType("1");
                        homePageField.setDataId(taskManage.getId());
                        homePageField.setTitle(taskManage.getTitle());
                        homePageField.setDemandName(taskManage.getDemandName());
                        homePageField.setDataTime(DateUtils.formatDateTime(taskManage.getCreateTime()));
                        homePageField.setEndTime(DateUtils.formatDateTime(taskManage.getEndTime()));
                        resultList.add(homePageField);
                    }
                    total = taskResult.getCount();
                }
            }else
//================================================================================================

//===========================加载网评任务反馈数据==========================================
            if (opeStatus.equals("0") && userFlags.contains("2")){
                EsSearchRequest.EsSearchRequestBuilder searchRequestBuilder = EsSearchRequest.builder();
                //bool的子句
                EsRequestModel model = new EsRequestModel();
                model.setUserId(user.getId());
                model.setPage(page_int);
                model.setLimit(limit_int);
                model.setBackStatus(status);
                model.setTitle(title);
//            model.setGtEndTime(MapUtils.getString(params,"gtEndTime"));
//            String backStatus = MapUtils.getString(params,"backStatus");
//            if (StringUtil.isNotNullOrEmpty(backStatus)){
//                model.setBackStatus(backStatus);
//            }
//
//            String curWeek = MapUtils.getString(params,"curWeek");
//            if (StringUtil.isNotNullOrEmpty(curWeek)){
//                LocalDate date = LocalDate.now();
//                model.setBeginTimestr(WPDateUtil.getStartOrEndDayOfWeek(date,true));
//                model.setEndTimestr(WPDateUtil.getStartOrEndDayOfWeek(date,false));
//            }
                BoolQueryBuilder boolQueryBuilder = esService.createQueryBuilder(model);
                //设置页码及每页显示条数
                searchRequestBuilder.curPage(model.getPage()).pageSize(model.getLimit());
                //添加排序
                EsSort esSort = new EsSort("publishTime", SortOrder.DESC);
                //searchRequestBuilder.esSort(esSort);

                EsSearchRequest searchRequest = searchRequestBuilder.queryBuilder(boolQueryBuilder).build();
                searchRequest.setIndexName(StringUtils.isBlank(model.getIndexAlias())? EsSearchConfig.indexName : model.getIndexAlias());
                EsSearchResponse response = esService.search(searchRequest, EsArticleData.class);
                if (!response.getList().isEmpty()){
                    List<EsArticleData> tmplist = response.getList();
                    for (EsArticleData entity:tmplist){
                        HomePageField homePageField = new HomePageField();
                        homePageField.setDataType("2");
                        homePageField.setDataId(entity.getTaskId());
                        homePageField.setTitle(entity.getTitle());
                        homePageField.setDemandName(entity.getDemandName());
                        homePageField.setDataTime(StringUtil.isNotNullOrEmpty(entity.getPublishTime())?entity.getPublishTime():"");
                        homePageField.setEndTime(entity.getEndTime());
                        resultList.add(homePageField);
                    }
                    total = response.getCount();
                }
            }else
//========================================================================================================

//====================================加载制作任务发布数据==========================================
            if (opeStatus.equals("1") && userFlags.contains("3")){
                params.put("publishStatus",status);
                params.put("page",page_long);
                params.put("limit",limit_long);
                params.put("title",title);
                PageResult makeResult = makeManageService.findMakeManageList(params, user);
                if (!makeResult.getData().isEmpty()){
                    List<MakeManage> tmplist = makeResult.getData();
                    for (MakeManage entity:tmplist){
                        HomePageField homePageField = new HomePageField();
                        homePageField.setDataType("3");
                        homePageField.setDataId(entity.getId());
                        homePageField.setTitle(entity.getTitle());
                        homePageField.setDemandName(entity.getReportRequireName());
                        homePageField.setDataTime(DateUtils.formatDateTime(entity.getCreateTime()));
                        homePageField.setEndTime(DateUtils.formatDateTime(entity.getEndTime()));
                        resultList.add(homePageField);
                    }
                    total = makeResult.getCount();
                }
            }else
//==================================================================================================

//=================================加载制作任务反馈数据==========================================
            if (opeStatus.equals("1") &&  userFlags.contains("4")){
                params.put("backStatus",status);
                params.put("page",page_long);
                params.put("limit",limit_long);
                params.put("title",title);
                PageResult makeBackResult = makeBackService.findMakeBackList(params, user);
                if (!makeBackResult.getData().isEmpty()){
                    List<MakeManage> tmplist = makeBackResult.getData();
                    for (MakeManage entity:tmplist){
                        HomePageField homePageField = new HomePageField();
                        homePageField.setDataType("4");
                        homePageField.setDataId(entity.getId());
                        homePageField.setTitle(entity.getTitle());
                        homePageField.setDemandName(entity.getReportRequireName());
                        homePageField.setDataTime(DateUtils.formatDateTime(entity.getPublishTime()));
                        homePageField.setEndTime(DateUtils.formatDateTime(entity.getEndTime()));
                        resultList.add(homePageField);
                    }
                    total = makeBackResult.getCount();
                }
            }
//===============================================================================================

            return PageResult.<HomePageField>builder().count(total).data(resultList).build();
        } catch (Exception e) {
            log.error("查询异常", e);
            return PageResult.failed("查询异常");
        }
    }

    private List getResUserFlags(HttpServletRequest request,LoginAppUser user){
        List userFlags = new ArrayList();//当前用户标志 1:任务发布人 2:任务办理人
        //获取当前用户的权限菜单，根据菜单判断当前用户是任务发布人还是任务办理人
        String userId = user.getId();
        if (StringUtil.isNullOrEmpty(userId)){
            return userFlags;
        }
//        Object userFlags_obj = redisRepository.get(userId);
//        if (userFlags_obj == null){
//            Object resource = this.irbacService.getCurrentResByUser(request, user);
//            if (resource != null){
//                if (resource instanceof ArrayList) {
                    List<Resource> list = user.getResList();
                    ArrayList<String> urlList = new ArrayList();
                    mergeResUrl(list,urlList);

                    for (String url: urlList){
                        if ("#/task/publishTaskList".equals(url)){
                            userFlags.add("1");
                        }else if ("#/task/executeTaskList".equals(url)){
                            userFlags.add("2");
                        }else if ("#/makeTask/makeTaskList".equals(url)){
                            userFlags.add("3");
                        }else if ("#/makeTask/makeBackList".equals(url)){
                            userFlags.add("4");
                        }
                    }
//                }
//                redisRepository.set(userId,userFlags);
//            }
//        }else{
//            userFlags = (List)userFlags_obj;
//        }
        return userFlags;
    }

    private void mergeResUrl(List resList,ArrayList urlList){
        for (Object object: resList){
            JSONObject jsonObject = (JSONObject)JSON.toJSON(object);
            String url = jsonObject.getString("url");
            if (StringUtil.isNotNullOrEmpty(url)&& !url.trim().equals("'javascript:;'") && url.trim().indexOf('#') == 0) {
                urlList.add(url);
            }

            if (jsonObject.get("subRes") != null){
                JSONArray subArray = (JSONArray) jsonObject.get("subRes");
                if (subArray != null && subArray.size()>0){
                    ArrayList subList = new ArrayList();
                    subArray.forEach(studentJson -> {
                        JSONObject obj = (JSONObject)studentJson;
                        subList.add(obj);
                    });

                    mergeResUrl(subList,urlList);
                }
            }
        }

    }

}
