package com.yirong.review.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.annotation.LoginUser;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.enumeration.CodeEnum;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.service.AbstractAdminService;
import com.yirong.csp.common.utils.DateUtils;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.*;
import com.yirong.review.es.config.EsSearchConfig;
import com.yirong.review.es.model.*;
import com.yirong.review.es.service.IEsService;
import com.yirong.review.service.IKafkaService;
import com.yirong.review.service.ITaskBackFileService;
import com.yirong.review.service.ITaskBackService;
import com.yirong.review.service.ITaskManageService;
import com.yirong.review.util.StringUtil;
import com.yirong.review.util.WPDateUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author hmq
 * @Company 福建亿榕信息技术有限公司
 * @since 2022/4/15
 */

@Api(tags = "任务处理反馈相关接口")
@Slf4j
@RestController
@RequestMapping("/taskBack")
public class TaskBackController {

    @Autowired
    private ITaskManageService taskManageService;
    @Autowired
    private AbstractAdminService adminService;

    @Autowired
    private ITaskBackFileService taskBackFileService;
    @Autowired
    private ITaskBackService taskBackService;
    @Autowired
    private IEsService esService;
    @Autowired
    private IKafkaService kafkaService;

    @ApiOperation(value = "查询列表", notes = "")
    @RequestMapping(value = "/findTaskBackList", method = RequestMethod.GET)
    @CspOperLog(description = "任务处理反馈-查询列表", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public PageResult findTaskExecuteBackList(@RequestParam Map<String,Object> params, @LoginUser(isFull = true) User user) {
        //查询当前用户信息
        user = adminService.findByUserName(user.getUserName());
        try {
            EsSearchRequest.EsSearchRequestBuilder searchRequestBuilder = EsSearchRequest.builder();
            //bool的子句
            EsRequestModel model = new EsRequestModel();
            model.setUserId(user.getId());
            model.setPage(MapUtils.getInteger(params,"page"));
            model.setLimit(MapUtils.getInteger(params,"limit"));
            model.setGtEndTime(MapUtils.getString(params,"gtEndTime"));
            String backStatus = MapUtils.getString(params,"backStatus");
            if (StringUtil.isNotNullOrEmpty(backStatus)){
                model.setBackStatus(backStatus);
            }

            String curWeek = MapUtils.getString(params,"curWeek");
            if (StringUtil.isNotNullOrEmpty(curWeek)){
                LocalDate date = LocalDate.now();
                model.setBeginTimestr(WPDateUtil.getStartOrEndDayOfWeek(date,true));
                model.setEndTimestr(WPDateUtil.getStartOrEndDayOfWeek(date,false));
            }

            BoolQueryBuilder boolQueryBuilder = esService.createQueryBuilder(model);

            //设置页码及每页显示条数
            searchRequestBuilder.curPage(model.getPage()).pageSize(model.getLimit());
            //添加排序
            EsSort esSort = new EsSort("publishTime.keyword", SortOrder.DESC);
            searchRequestBuilder.esSort(esSort);

            EsSearchRequest searchRequest = searchRequestBuilder.queryBuilder(boolQueryBuilder).build();
            searchRequest.setIndexName(StringUtils.isBlank(model.getIndexAlias())? EsSearchConfig.indexName : model.getIndexAlias());
            EsSearchResponse response = esService.search(searchRequest, EsArticleData.class);

            return PageResult.builder().count(response.getCount()).data(response.getList()).build();
        } catch (Exception e) {
            log.error("查询异常", e);
            return PageResult.failed("查询异常");
        }
    }

    @ApiOperation("根据id查询任务反馈")
    @GetMapping("/selectById")
    @CspOperLog(description = "根据id查询任务反馈", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result<TaskBack> selectById(String taskid,String backid) {
        TaskManage taskManage = taskManageService.getById(taskid);
        String excuteBackTable = taskManage.getExcuteBackTable();
        //rm_task_back_file_ rm_task_execute_back_
        TaskBack entity = taskBackService.selectById("rm_task_execute_back_" + excuteBackTable, backid);
        if (entity != null){
            List<TaskBackFile> fileList = taskBackService.selectFileByBackId("rm_task_back_file_"+excuteBackTable,entity.getId());
            if(fileList!=null&&fileList.size()>0){
                entity.setTaskBackFiles(fileList);
            }
        }

        return Result.succeedWith(entity, CodeEnum.SUCCESS.getCode(), "查询成功");
    }


    @ApiOperation("根据id查询任务反馈")
    @GetMapping("/selectByTaskAndUserId")
    @CspOperLog(description = "根据id查询任务反馈", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result<TaskBack> selectByTaskAndUserId(String taskid,@LoginUser(isFull = true) User user) {
        //查询当前用户信息
        user = adminService.findByUserName(user.getUserName());

        TaskManage taskManage = taskManageService.getById(taskid);
        String excuteBackTable = taskManage.getExcuteBackTable();
        //rm_task_back_file_ rm_task_execute_back_
        TaskBack entity = taskBackService.selectByTaskAndUserId("rm_task_execute_back_" + excuteBackTable,
                taskid,user.getId());
        if (entity != null){
            List<TaskBackFile> fileList = taskBackService.selectFileByBackId("rm_task_back_file_"+excuteBackTable,entity.getId());
            if(fileList!=null&&fileList.size()>0){
                entity.setTaskBackFiles(fileList);
            }
        }

        return Result.succeedWith(entity, CodeEnum.SUCCESS.getCode(), "查询成功");
    }

    @ApiOperation("根据id查询任务反馈")
    @GetMapping("/selectByTaskId")
    @CspOperLog(description = "根据id查询任务反馈", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public PageResult selectByTaskId(@RequestParam Map<String, Object> params) {
        TaskManage taskManage = taskManageService.getById(MapUtils.getString(params,"taskid"));
        if (taskManage == null) return PageResult.failed("查询失败");
        String excuteBackTable = taskManage.getExcuteBackTable();

        long curPage = MapUtils.getLong(params, "page");
        long limit = MapUtils.getLong(params, "limit");
        params.put("excuteBackTable","rm_task_execute_back_" + excuteBackTable);
        Page<TaskBack> page = new Page<>(curPage, limit);
        List<TaskBack> list = taskBackService.selectByTaskId(page,params);
//        if (!list.isEmpty()){
//            for (MakeBack entity : list){
//                QueryWrapper<TaskFile> fileQueryWrapper = new QueryWrapper<TaskFile>();
//                fileQueryWrapper.eq("task_id",entity.getId());
//                List<TaskFile> filelist = taskFileService.list(fileQueryWrapper);
//                if(list!=null&&list.size()>0){
//                    entity.setTaskFiles(filelist);
//                }
//            }
//        }
        return PageResult.<TaskBack>builder().data(list).code(0).count(page.getTotal()).build();
    }


    @ApiOperation("根据id查询任务处理执行情况")
    @GetMapping("/getBackCountByTaskId")
    @CspOperLog(description = "根据id查询任务处理执行情况", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result<TaskBack> getBackCountById(String taskId) {
        TaskManage taskManage = taskManageService.getById(taskId);
        if (taskManage == null) return Result.failed("查询失败");
        String excuteBackTable = taskManage.getExcuteBackTable();

        List<TaskBack> tasks = taskBackService.getBackCountByTaskId("rm_task_execute_back_" + excuteBackTable,taskId);
        TaskBack entity = null;
        if (!tasks.isEmpty() && tasks.size()>0){
            entity = new TaskBack();
            for (TaskBack tmp : tasks){
                if ("0".equals(tmp.getBackStatus())){
                    entity.setTodoNum(tmp.getTmpNum());
                }else{
                    entity.setDoneNum(tmp.getTmpNum());
                }
            }
        }

        return Result.succeedWith(entity, CodeEnum.SUCCESS.getCode(), "查询成功");
    }


    @ApiOperation("新增或修改任务反馈表")
    @PostMapping("/saveOrUpdateBack")
    @CspOperLog(description = "新增或修改任务反馈表", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.ADD)
    public Result<TaskBack> saveOrUpdateBack(@LoginUser(isFull = true) User user, @RequestBody TaskBack taskExecuteBack) {
        TaskManage taskManage = taskManageService.getById(taskExecuteBack.getTaskId());
        taskExecuteBack.setExcuteBackTable(taskManage.getExcuteBackTable());
        //查询当前用户信息
        user = adminService.findByUserName(user.getUserName());
        taskExecuteBack.setUser(user);
        Map map = new HashMap();
        map.put("type","updateTaskBack");
        map.put("taskBack",taskExecuteBack);
        kafkaService.sendMsg(null,map);

        return Result.succeedWith(null, CodeEnum.SUCCESS.getCode(), "修改成功");
    }

}
