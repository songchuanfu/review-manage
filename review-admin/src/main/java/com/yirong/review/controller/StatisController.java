package com.yirong.review.controller;


import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
import com.yirong.review.entity.vo.ContentTotal;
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
	private OrgnizationDao orgnizationDao;
	@Autowired
	private IUserService userService;
	@Autowired
	private IMakeBackService makeBackService;
	@Autowired
	private ITaskBackService taskBackService;
	@Autowired
	private IEsService esService;
	@Autowired
	private IContentSingleStatisticsService contentSingleStatisticsService;
	@Autowired
	private SecurityService securityService;


	@RequestMapping(value = "/getUnitStatisList", method = RequestMethod.GET)
	@CspOperLog(description = "按单位统计", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
	public PageResult getUnitStatistics(@RequestParam Map<String, Object> params) {
		try {
			//获取任务总量以及机构表所有单位
			PageResult<StatisField> pageResult = taskManageService.getTotalGroupByUnitId(params);
			List<StatisField> listTotal = pageResult.getData();

			if (!listTotal.isEmpty()) {
				String beginTime = MapUtils.getString(params, "beginTime");
				String endTime = MapUtils.getString(params, "endTime");
				DecimalFormat df = new DecimalFormat("0.00");
				String unitIds = "";
				for (StatisField statisField : listTotal) {
					String unitId = statisField.getUnitId();
					//计算任务完成数=任务总数-未完成任务数
					Map<String, Object> todo_params = new HashMap<>(1);
					todo_params.put("unitId", unitId.toString().split(","));
					todo_params.put("backStatus", "0");//读取未完成的任务数
					todo_params.put("beginTime", beginTime);
					todo_params.put("endTime", endTime);
					todo_params.put("taskId", MapUtils.getString(params, "taskId"));
					try {
						int todoCount = 0;
						List<TaskBack> taskBacks = taskBackService.personListGroupUnitId(null, todo_params);
						if (taskBacks != null && taskBacks.size() > 0) {
							todoCount = taskBacks.get(0).getTodoNum();
						}
						int taskNum = statisField.getTaskNum();
						int taskDoneNum = statisField.getTaskNum() - todoCount;
						// 任务完成量
						statisField.setTaskDoneNum(taskDoneNum);
						double num = taskNum == 0 ? 0 : (double)taskDoneNum / taskNum * 100;
						statisField.setTaskDoneRate(Double.valueOf(df.format(num)));//任务完成率
					} catch (Exception e) {
						// TODO Auto-generated catch block
						log.error("按单位统计按taskId分组查询失败", e);
					}
					unitIds += unitId + ",";
					
				}

				if (unitIds.endsWith(",")) {
					unitIds = unitIds.substring(0, unitIds.length() - 1);
				}

				//获取任务完成人次分组
				Map<String, Object> taskPersonNum_Params = new HashMap<String, Object>();
				taskPersonNum_Params.put("unitId", unitIds.toString().split(","));
				taskPersonNum_Params.put("backStatus", "1");
				taskPersonNum_Params.put("beginTime", beginTime);
				taskPersonNum_Params.put("endTime", endTime);
				taskPersonNum_Params.put("taskId", MapUtils.getString(params, "taskId"));
				try {
					List<TaskBack> taskBacks = taskBackService.personListGroupUnitId(null, taskPersonNum_Params);
					if (taskBacks != null && !taskBacks.isEmpty()) {
						for (TaskBack data : taskBacks) {
							String tmp_unitId = data.getUnitId();
							if (StringUtil.isNotNullOrEmpty(tmp_unitId)) {
								//遍历总量
								for (StatisField statisField : listTotal) {
									if (tmp_unitId.equals(statisField.getUnitId())) {
										// 赋值任务完成人次--已完成量
										statisField.setTaskPersonNum(data.getDoneNum());
										break;
									}
								}
							}
						}
					}
				} catch (Exception e) {
					// TODO Auto-generated catch block
					log.error("按单位统计获取任务完成人次分组查询失败", e);
				}
				// 获取任务未完成人次分组
				taskPersonNum_Params.put("backStatus", "0");
				try {
					List<TaskBack> taskBacks = taskBackService.personListGroupUnitId(null, taskPersonNum_Params);
					if (taskBacks != null && !taskBacks.isEmpty()) {
						for (TaskBack data : taskBacks) {
							String tmp_unitId = data.getUnitId();
							if (StringUtil.isNotNullOrEmpty(tmp_unitId)) {
								for (StatisField statisField : listTotal) {//遍历总量
									if (tmp_unitId.equals(statisField.getUnitId())) {
										// 赋值任务完成人次--未完成量
										statisField.setTaskPersonNum(data.getTodoNum());
										break;
									}
								}
							}
						}
					}
				} catch (Exception e) {
					// TODO Auto-generated catch block
					log.error("按单位统计获取任务未完成人次分组查询失败", e);
				}


				//获取网评制作完成次数
				Map<String, Object> make_params = new HashMap<>();
				make_params.put("unitId", unitIds.split(","));
				make_params.put("beginTime", beginTime);
				make_params.put("endTime", endTime);
				List<StatisField> make_list = makeBackService.getMakeGroupByUnitId(make_params);
				if (!make_list.isEmpty()) {
					for (StatisField tmp : make_list) {
						String tmp_unitId = tmp.getUnitId();
						if (StringUtil.isNotNullOrEmpty(tmp_unitId)) {
							for (StatisField statisField : listTotal) {//遍历总量
								if (tmp_unitId.equals(statisField.getUnitId())) {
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
	public PageResult getPersonStatisList(@RequestParam Map<String, Object> params) {
		try {
			//获取任务总量以及机构表所有单位
			String beginTime = MapUtils.getString(params, "beginTime");
			String endTime = MapUtils.getString(params, "endTime");
			DecimalFormat df = new DecimalFormat("0.00");
			StringBuilder userIds = new StringBuilder();
			String unitIds = MapUtils.getString(params, "unitId");

			List<StatisField> dataList = new ArrayList<>();
			//计算任务完成数=任务总数-未完成任务数
			Map<String,Object> todoParams = new HashMap<>(1);
			if (StringUtil.isNotNullOrEmpty(MapUtils.getString(params,"unitId"))){
				todoParams.put("unitId", unitIds.toString().split(","));
			}
			if (StringUtil.isNotNullOrEmpty(MapUtils.getString(params,"userName"))){
				todoParams.put("userName",MapUtils.getString(params,"userName"));
			}
			if (StringUtil.isNotNullOrEmpty(MapUtils.getString(params,"taskId"))){
				todoParams.put("taskId",MapUtils.getString(params,"taskId"));
			}
			if (StringUtil.isNotNullOrEmpty(MapUtils.getString(params,"taskId"))){
				todoParams.put("taskId",MapUtils.getString(params,"taskId"));
			}
			if (StringUtil.isNotNullOrEmpty(beginTime)) {
				todoParams.put("beginTime",beginTime);
			}
			if (StringUtil.isNotNullOrEmpty(endTime)) {
				todoParams.put("endTime", endTime);
			}

			Integer curPage = MapUtils.getInteger(params, "page");
			Integer limit = MapUtils.getInteger(params, "limit");
			Page<StatisField> page = new Page(curPage == null ? 0L : (long)curPage, limit == null ? -1L : (long)limit);
			
			try {
				List<TaskBack> list = taskBackService.personList(page, todoParams);
				if (list != null && !list.isEmpty()) {
					for (TaskBack taskBack : list) {
						String userId = taskBack.getUserId();
                        
                        StatisField statisField = new StatisField();
						statisField.setUserId(userId);
						userIds.append(userId).append(",");
						// 任务总量
						statisField.setTaskNum(taskBack.getTaskNum());
						Orgnization orgEntity = orgnizationDao.findOrgByUserId(userId);
						String deptName = orgEntity.getName();//部门名称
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
				log.error("按个人统计按userId分组查询失败", e);
			}


			if (userIds.toString().endsWith(",")) {
				userIds = new StringBuilder(userIds.substring(0, userIds.length() - 1));
			}

			// 获取任务完成人次分组--完成任务量
			Map<String,Object> taskPersonNumParams = new HashMap<>();
			taskPersonNumParams.put("userId", userIds.toString().split(","));
			taskPersonNumParams.put("backStatus","1");
			
			try {
				List<TaskBack> list = taskBackService.personList(null, taskPersonNumParams);
				if (list != null && !list.isEmpty()) {
					for (TaskBack taskBack : list) {
						String userId = taskBack.getUserId();
						if (StringUtil.isNotNullOrEmpty(userId)) {
							// 遍历总量
							for (StatisField statisField : dataList) {
								if (userId.equals(statisField.getUserId())) {
									// 赋值任务完成人次--已完成量
									statisField.setTaskPersonNum(taskBack.getDoneNum());
									// 任务完成率
									double num = (double)statisField.getTaskPersonNum() / statisField.getTaskNum() * 100;
									statisField.setTaskDoneRate(Double.valueOf(df.format(num)));
									break;
								}

							}
						}
					}
				}
			} catch (Exception e) {
				// TODO Auto-generated catch block
				log.error("按个人统计获取任务完成人次分组查询失败", e);
			}

			//获取网评制作完成次数
			Map<String, Object> makeParams = new HashMap<>(16);
			makeParams.put("userId", userIds.toString().split(","));
			makeParams.put("beginTime", beginTime);
			makeParams.put("endTime", endTime);
			List<StatisField> makeList = makeBackService.getMakeGroupByUserId(makeParams);
			if (!makeList.isEmpty()) {
				for (StatisField tmp : makeList) {
					String tmpUserId = tmp.getUserId();
					if (StringUtil.isNotNullOrEmpty(tmpUserId)) {
						for (StatisField statisField : dataList) {//遍历总量
							if (tmpUserId.equals(statisField.getUserId())) {
								//赋值网评制作完成次数
								statisField.setMakePersonNum(tmp.getMakePersonNum());
								break;
							}
						}
					}
				}
			}
			return PageResult.<StatisField>builder().data(dataList).code(0).count(page.getTotal()).build();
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
	private BoolQueryBuilder createQueryBuilder(Map<String, Object> params) {
		BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
		if (params != null) {
			//单位id
			if (StringUtil.isNotNullOrEmpty(MapUtils.getString(params, "unitId"))) {
				String tem = MapUtils.getString(params, "unitId");
//                if(tem.indexOf("全部")!=-1) {
//                    tem=tem.replace("全部,", "");
//                }
				tem = tem.replace(",", " OR ");
				StringBuilder queryString = new StringBuilder("(" + tem + ")");
				QueryStringQueryBuilder queryStringQueryBuilder = QueryBuilders.queryStringQuery(queryString.toString());
				queryStringQueryBuilder.field("unitId");
				boolQueryBuilder.must(queryStringQueryBuilder);
			}
			//用户id
			if (StringUtil.isNotNullOrEmpty(MapUtils.getString(params, "userId"))) {
				String tem = MapUtils.getString(params, "userId");
//                if(tem.indexOf("全部")!=-1) {
//                    tem=tem.replace("全部,", "");
//                }
				tem = tem.replace(",", " OR ");
				StringBuilder queryString = new StringBuilder("(" + tem + ")");
				QueryStringQueryBuilder queryStringQueryBuilder = QueryBuilders.queryStringQuery(queryString.toString());
				queryStringQueryBuilder.field("userId");
				boolQueryBuilder.must(queryStringQueryBuilder);
			}

			if (StringUtils.isNotEmpty(MapUtils.getString(params, "userName"))) {
				TermQueryBuilder termQueryBuilder = QueryBuilders.termQuery("userName", MapUtils.getString(params, "userName"));
				boolQueryBuilder.must(termQueryBuilder);
			}

			if (StringUtils.isNotEmpty(MapUtils.getString(params, "taskId"))) {
				TermQueryBuilder termQueryBuilder = QueryBuilders.termQuery("taskId", MapUtils.getString(params, "taskId"));
				boolQueryBuilder.must(termQueryBuilder);
			}

			if (StringUtils.isNotEmpty(MapUtils.getString(params, "delFlag"))) {
				TermQueryBuilder termQueryBuilder = QueryBuilders.termQuery("delFlag", MapUtils.getString(params, "delFlag"));
				boolQueryBuilder.must(termQueryBuilder);
			}

			//时间范围
			if (MapUtils.getString(params, "beginTime") != null && MapUtils.getString(params, "endTime") != null) {
				String preDateStr = MapUtils.getString(params, "beginTime");
				String curDateStr = MapUtils.getString(params, "endTime");
				RangeQueryBuilder rangeQueryBuilder = QueryBuilders.rangeQuery("publishTime").gte(preDateStr).lte(curDateStr);
				boolQueryBuilder.filter(rangeQueryBuilder);
			}
			if (StringUtil.isNotNullOrEmpty(MapUtils.getString(params, "backStatus"))) {
				TermQueryBuilder termQueryBuilder = QueryBuilders.termQuery("backStatus", MapUtils.getString(params, "backStatus"));
				boolQueryBuilder.must(termQueryBuilder);
			}
			//关键词
			if (StringUtil.isNotNullOrEmpty(MapUtils.getString(params, "keyWord"))) {
				String[] keys = MapUtils.getString(params, "keyWord").split(";");
				StringBuilder queryString = null;
				for (String s : keys) {
					s = s.replace(",", " OR ");
					if (queryString == null) {
						queryString = new StringBuilder("(" + s + ")");
					} else {
						queryString.append(" AND ").append("(" + s + ")");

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
			return Result.succeedWith(list, 0, "查询成功");
		} catch (Exception e) {
			log.error("查询异常", e);
			return Result.failed("查询异常");
		}
	}

	@RequestMapping(value = "/getRwzlGroupByDemand", method = RequestMethod.GET)
	@CspOperLog(description = "统计分析-任务总量", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
	public Result getRwzlGroupBydemand(@RequestParam Map<String, Object> params) {
		try {
            /*EsSearchRequest.EsSearchRequestBuilder searchRequestBuilder = EsSearchRequest.builder();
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
//            System.out.println("转发数量="+zf_count);*/

			ContentTotal contentTotal = contentSingleStatisticsService.queryContentTotal();

			List<Map<String, Object>> list = new ArrayList<>();
			Map<String, Object> map_dz = new HashMap<>();
			map_dz.put("name", "点赞");
			map_dz.put("value", contentTotal.getLikes());
			list.add(map_dz);

			Map<String, Object> map_fx = new HashMap<>();
			map_fx.put("name", "分享");
			map_fx.put("value", contentTotal.getShares());
			list.add(map_fx);

			Map<String, Object> map_pl = new HashMap<>();
			map_pl.put("name", "评论");
			map_pl.put("value", contentTotal.getComments());
			list.add(map_pl);

			Map<String, Object> map_zf = new HashMap<>();
			map_zf.put("name", "转发");
			map_zf.put("value", contentTotal.getPushCount());
			list.add(map_zf);
            
            /*Map<String,Object> map_lll = new HashMap<>();
            map_lll.put("name","浏览量");
            map_lll.put("value", contentTotal.getViews());
            list.add(map_lll);
            
            Map<String,Object> map_fwl = new HashMap<>();
            map_fwl.put("name","访问量");
            map_lll.put("value", contentTotal.getVisitors());
            list.add(map_fwl);*/

			return Result.succeedWith(list, 0, "查询成功");
		} catch (Exception e) {
			log.error("查询异常", e);
			return Result.failed("查询异常");
		}
	}


	@ApiOperation(value = "首页-最新待办/已办", notes = "")
	@RequestMapping(value = "/getHomepageNewData", method = RequestMethod.GET)
	@CspOperLog(description = "首页-最新待办/已办", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
	public PageResult getHomepageNewData(@RequestParam Map<String, Object> params, HttpServletRequest request) {
		//查询当前用户信息
		LoginAppUser user = securityService.getCurrentUser();
		try {
			List userFlags = getResUserFlags(request, user);//当前用户标志 1:网评任务发布人 2:网评任务办理人 3：制作任务发布人 4：制作任务处理人

			int page_int = MapUtils.getInteger(params, "page");
			long page_long = MapUtils.getLong(params, "page");
			int limit_int = MapUtils.getInteger(params, "limit");
			long limit_long = MapUtils.getLong(params, "limit");
			String status = MapUtils.getString(params, "status");
			status = StringUtil.isNotNullOrEmpty(status) ? status : "0";
			long total = 0;
			List<HomePageField> resultList = new ArrayList<>();
//=================================加载网评任务发布数据==========================================
			if (userFlags.contains("1")) {
				params.put("publishStatus", status);
				params.put("page", page_long);
				params.put("limit", limit_long);
				PageResult taskResult = taskManageService.findTaskManageList(params, user);
				if (!taskResult.getData().isEmpty()) {
					List<TaskManage> tmplist = taskResult.getData();
					for (TaskManage taskManage : tmplist) {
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
			if (userFlags.contains("2")) {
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
				searchRequest.setIndexName(StringUtils.isBlank(model.getIndexAlias()) ? EsSearchConfig.indexName : model.getIndexAlias());
				try {
					EsSearchResponse response = esService.search(searchRequest, EsArticleData.class);
					if (!response.getList().isEmpty()) {
						List<EsArticleData> tmplist = response.getList();
						for (EsArticleData entity : tmplist) {
							HomePageField homePageField = new HomePageField();
							homePageField.setDataType("2");
							homePageField.setDataId(entity.getTaskId());
							homePageField.setTitle(entity.getTitle());
							homePageField.setDemandName(entity.getDemandName());
							homePageField.setDataTime(StringUtil.isNotNullOrEmpty(entity.getPublishTime()) ? entity.getPublishTime() : "");
							resultList.add(homePageField);
						}
						total = total + response.getCount();
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
//========================================================================================================

//====================================加载制作任务发布数据==========================================
			if (userFlags.contains("3")) {
				params.put("publishStatus", status);
				params.put("page", page_long);
				params.put("limit", limit_long);
				PageResult makeResult = makeManageService.findMakeManageList(params, user);
				if (!makeResult.getData().isEmpty()) {
					List<MakeManage> tmplist = makeResult.getData();
					for (MakeManage entity : tmplist) {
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
			if (userFlags.contains("4")) {
				params.put("backStatus", status);
				params.put("page", page_long);
				params.put("limit", limit_long);
				PageResult makeBackResult = makeBackService.findMakeBackList(params, user);
				if (!makeBackResult.getData().isEmpty()) {
					List<MakeManage> tmplist = makeBackResult.getData();
					for (MakeManage entity : tmplist) {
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
			if (resultList.size() > limit_int) {
				newResultList = resultList.subList(0, limit_int);
			} else {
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
			List userFlags = getResUserFlags(request, user);//当前用户标志 1:网评任务发布人 2:网评任务办理人 3：制作任务发布人 4：制作任务处理人
			int total = 0;
			if (userFlags.contains("1")) {
				Map<String, Object> params = new HashMap<>();
				params.put("page", 1);
				params.put("limit", 1);
				params.put("publishStatus", "1");
				params.put("gtEndTime", DateUtils.formatDateTime(new Date()));
				PageResult pageResult = taskManageService.findTaskManageList(params, user);
				total += pageResult.getCount();
			} else if (userFlags.contains("2")) {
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

				try {
					EsSearchRequest searchRequest = searchRequestBuilder.queryBuilder(boolQueryBuilder).build();
					searchRequest.setIndexName(StringUtils.isBlank(model.getIndexAlias()) ? EsSearchConfig.indexName : model.getIndexAlias());
					EsSearchResponse response = esService.search(searchRequest, EsArticleData.class);
					total += response.getCount();
				} catch (Exception e) {
					e.printStackTrace();
				}
			}

			if (userFlags.contains("3")) {
				Map<String, Object> params = new HashMap<>();
				params.put("page", 1);
				params.put("limit", 1);
				params.put("publishStatus", "1");
				params.put("gtEndTime", DateUtils.formatDateTime(new Date()));
				PageResult pageResult = makeManageService.findMakeManageList(params, user);
				total += pageResult.getCount();
			} else if (userFlags.contains("4")) {
				Map<String, Object> params = new HashMap<>();
				params.put("page", 1);
				params.put("limit", 1);
				params.put("gtEndTime", DateUtils.formatDateTime(new Date()));
				PageResult pageResult = makeBackService.findMakeBackList(params, user);
				total += pageResult.getCount();
			}

			return Result.succeedWith(total, 0, "查询成功");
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
			long total = 0;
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

			try {
				EsSearchRequest searchRequest = searchRequestBuilder.queryBuilder(boolQueryBuilder).build();
				searchRequest.setIndexName(StringUtils.isBlank(model.getIndexAlias()) ? EsSearchConfig.indexName : model.getIndexAlias());
				EsSearchResponse response = esService.search(searchRequest, EsArticleData.class);
				total = total + response.getCount();
			} catch (Exception e) {
				e.printStackTrace();
			}
//========================================================================================================


//=================================加载制作任务反馈数据==========================================
			Map params = new HashMap();
			params.put("backStatus", "1");
			params.put("page", 1);
			params.put("limit", 1);
			PageResult makeBackResult = makeBackService.findMakeBackList(params, user);
			total = total + makeBackResult.getCount();
//===============================================================================================

			return Result.succeedWith(total, 0, "查询成功");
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
			long total = 0;
//===========================加载网评任务反馈数据==========================================
			LocalDate date = LocalDate.now();
			EsSearchRequest.EsSearchRequestBuilder searchRequestBuilder = EsSearchRequest.builder();
			//bool的子句
			EsRequestModel model = new EsRequestModel();
			model.setUserId(user.getId());
			model.setPage(1);
			model.setLimit(1);
			model.setBackStatus("1");
			model.setBeginTimestr(WPDateUtil.getStartOrEndDayOfWeek(date, true));
			model.setEndTimestr(WPDateUtil.getStartOrEndDayOfWeek(date, false));
			BoolQueryBuilder boolQueryBuilder = esService.createQueryBuilder(model);
			//设置页码及每页显示条数
			searchRequestBuilder.curPage(model.getPage()).pageSize(model.getLimit());
			//添加排序
			EsSort esSort = new EsSort("publishTime", SortOrder.DESC);
			//searchRequestBuilder.esSort(esSort);

			try {
				EsSearchRequest searchRequest = searchRequestBuilder.queryBuilder(boolQueryBuilder).build();
				searchRequest.setIndexName(StringUtils.isBlank(model.getIndexAlias()) ? EsSearchConfig.indexName : model.getIndexAlias());
				EsSearchResponse response = esService.search(searchRequest, EsArticleData.class);
				total = total + response.getCount();
			} catch (Exception e) {
				e.printStackTrace();
			}
//========================================================================================================

//=================================加载制作任务反馈数据==========================================
			Map params = new HashMap();
			params.put("backStatus", "1");
			params.put("page", 1);
			params.put("limit", 1);
			params.put("beginTimeStr", WPDateUtil.getStartOrEndDayOfWeek(date, true));
			params.put("endTimeStr", WPDateUtil.getStartOrEndDayOfWeek(date, false));
			PageResult makeBackResult = makeBackService.findMakeBackList(params, user);
			total = total + makeBackResult.getCount();
//===============================================================================================

			return Result.succeedWith(total, 0, "查询成功");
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
			long total = 0;
			Map params = new HashMap();
			params.put("publishStatus", "1");
			params.put("page", 1);
			params.put("limit", 1);
//=================================加载网评任务发布数据==========================================
			PageResult taskResult = taskManageService.findTaskManageList(params, user);
			total = total + taskResult.getCount();
//================================================================================================


//====================================加载制作任务发布数据==========================================
			PageResult makeResult = makeManageService.findMakeManageList(params, user);
			total = total + makeResult.getCount();
//==================================================================================================
			return Result.succeedWith(total, 0, "查询成功");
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
			long total = 0;
			LocalDate date = LocalDate.now();
			Map params = new HashMap();
			params.put("publishStatus", "1");
			params.put("page", 1);
			params.put("limit", 1);
			params.put("publishBeginTime", WPDateUtil.getStartOrEndDayOfWeek(date, true));
			params.put("publishEndTime", WPDateUtil.getStartOrEndDayOfWeek(date, false));
//=================================加载网评任务发布数据==========================================
			PageResult taskResult = taskManageService.findTaskManageList(params, user);
			total = total + taskResult.getCount();
//================================================================================================


//====================================加载制作任务发布数据==========================================
			PageResult makeResult = makeManageService.findMakeManageList(params, user);
			total = total + makeResult.getCount();
//==================================================================================================
			return Result.succeedWith(total, 0, "查询成功");
		} catch (Exception e) {
			log.error("查询异常", e);
			return Result.failed("查询异常");
		}
	}


	@ApiOperation(value = "首页-更多-最新待办/已办", notes = "")
	@RequestMapping(value = "/getHomeMoreTodo", method = RequestMethod.GET)
	@CspOperLog(description = "首页-更多-最新待办/已办", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
	public PageResult getHomeMoreTodo(@RequestParam Map<String, Object> params, HttpServletRequest request) {
		//查询当前用户信息
		LoginAppUser user = securityService.getCurrentUser();
		try {
			List userFlags = getResUserFlags(request, user);//当前用户标志 1:网评任务发布人 2:网评任务办理人 3：制作任务发布人 4：制作任务处理人
			String title = MapUtils.getString(params, "title");
			//按照目前的逻辑一个用户不会同时是发布人和办理人，所以当前api设计为每次请求只会读取（网评任务发布、网评任务办理、制作任务发布、制作任务处理）其中一种数据返回
			int page_int = MapUtils.getInteger(params, "page");
			long page_long = MapUtils.getLong(params, "page");
			int limit_int = MapUtils.getInteger(params, "limit");
			long limit_long = MapUtils.getLong(params, "limit");
			String opeStatus = MapUtils.getString(params, "opeStatus");//查询类型 0：网评待办 1：制作待办
			opeStatus = StringUtil.isNotNullOrEmpty(opeStatus) ? opeStatus : "0";
			String status = "0";

			long total = 0;
			List<HomePageField> resultList = new ArrayList<>();
//=================================加载网评任务发布数据==========================================
			if (opeStatus.equals("0") && userFlags.contains("1")) {
				params.put("publishStatus", status);
				params.put("page", page_long);
				params.put("limit", limit_long);
				params.put("title", title);
				PageResult taskResult = taskManageService.findTaskManageList(params, user);
				if (!taskResult.getData().isEmpty()) {
					List<TaskManage> tmplist = taskResult.getData();
					for (TaskManage taskManage : tmplist) {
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
			} else
//================================================================================================

//===========================加载网评任务反馈数据==========================================
				if (opeStatus.equals("0") && userFlags.contains("2")) {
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

					try {
						EsSearchRequest searchRequest = searchRequestBuilder.queryBuilder(boolQueryBuilder).build();
						searchRequest.setIndexName(StringUtils.isBlank(model.getIndexAlias()) ? EsSearchConfig.indexName : model.getIndexAlias());
						EsSearchResponse response = esService.search(searchRequest, EsArticleData.class);
						if (!response.getList().isEmpty()) {
							List<EsArticleData> tmplist = response.getList();
							for (EsArticleData entity : tmplist) {
								HomePageField homePageField = new HomePageField();
								homePageField.setDataType("2");
								homePageField.setDataId(entity.getTaskId());
								homePageField.setTitle(entity.getTitle());
								homePageField.setDemandName(entity.getDemandName());
								homePageField.setDataTime(StringUtil.isNotNullOrEmpty(entity.getPublishTime()) ? entity.getPublishTime() : "");
								homePageField.setEndTime(entity.getEndTime());
								resultList.add(homePageField);
							}
							total = response.getCount();
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
				} else
//========================================================================================================

//====================================加载制作任务发布数据==========================================
					if (opeStatus.equals("1") && userFlags.contains("3")) {
						params.put("publishStatus", status);
						params.put("page", page_long);
						params.put("limit", limit_long);
						params.put("title", title);
						PageResult makeResult = makeManageService.findMakeManageList(params, user);
						if (!makeResult.getData().isEmpty()) {
							List<MakeManage> tmplist = makeResult.getData();
							for (MakeManage entity : tmplist) {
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
					} else
//==================================================================================================

//=================================加载制作任务反馈数据==========================================
						if (opeStatus.equals("1") && userFlags.contains("4")) {
							params.put("backStatus", status);
							params.put("page", page_long);
							params.put("limit", limit_long);
							params.put("title", title);
							PageResult makeBackResult = makeBackService.findMakeBackList(params, user);
							if (!makeBackResult.getData().isEmpty()) {
								List<MakeManage> tmplist = makeBackResult.getData();
								for (MakeManage entity : tmplist) {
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

	private List getResUserFlags(HttpServletRequest request, LoginAppUser user) {
		List userFlags = new ArrayList();//当前用户标志 1:任务发布人 2:任务办理人
		//获取当前用户的权限菜单，根据菜单判断当前用户是任务发布人还是任务办理人
		String userId = user.getId();
		if (StringUtil.isNullOrEmpty(userId)) {
			return userFlags;
		}
//        Object userFlags_obj = redisRepository.get(userId);
//        if (userFlags_obj == null){
//            Object resource = this.irbacService.getCurrentResByUser(request, user);
//            if (resource != null){
//                if (resource instanceof ArrayList) {
		List<Resource> list = user.getResList();
		ArrayList<String> urlList = new ArrayList();
		mergeResUrl(list, urlList);

		//当前用户标志 1:网评任务发布人 2:网评任务办理人 3：制作任务发布人 4：制作任务处理人
		for (String url : urlList) {
			if ("#/task/publishTaskList".equals(url) || "#/task/auditTaskList".equals(url)) {
				userFlags.add("1");
			} else if ("#/task/executeTaskList".equals(url)) {
				userFlags.add("2");
			} else if ("#/makeTask/makeTaskList".equals(url) || "#/makeTask/auditTaskList".equals(url)) {
				userFlags.add("3");
			} else if ("#/makeTask/makeBackList".equals(url)) {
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

	private void mergeResUrl(List resList, ArrayList urlList) {
		for (Object object : resList) {
			JSONObject jsonObject = (JSONObject)JSON.toJSON(object);
			String url = jsonObject.getString("url");
			if (StringUtil.isNotNullOrEmpty(url) && !url.trim().equals("'javascript:;'") && url.trim().indexOf('#') == 0) {
				urlList.add(url);
			}

			if (jsonObject.get("subRes") != null) {
				JSONArray subArray = (JSONArray)jsonObject.get("subRes");
				if (subArray != null && subArray.size() > 0) {
					ArrayList subList = new ArrayList();
					subArray.forEach(studentJson -> {
						JSONObject obj = (JSONObject)studentJson;
						subList.add(obj);
					});

					mergeResUrl(subList, urlList);
				}
			}
		}

	}

}
