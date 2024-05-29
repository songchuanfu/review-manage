package com.yirong.review.controller;


import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.annotation.LoginUser;
import com.yirong.csp.common.constant.CommonConstant;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.enumeration.CodeEnum;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.exception.BusinessException;
import com.yirong.csp.common.service.AbstractAdminService;
import com.yirong.csp.common.utils.VerifyUtil;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.TaskBack;
import com.yirong.review.entity.TaskBackFile;
import com.yirong.review.entity.TaskManage;
import com.yirong.review.entity.UserPoints;
import com.yirong.review.rocketmq.enums.MessageCodeEnum;
import com.yirong.review.rocketmq.producer.MessageProducer;
import com.yirong.review.service.IKafkaService;
import com.yirong.review.service.ITaskBackService;
import com.yirong.review.service.ITaskManageService;
import com.yirong.review.service.IUserPointsService;
import com.yirong.review.util.ChannelCodeUrlUtils;
import com.yirong.review.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.rocketmq.client.producer.SendResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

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
    private ITaskBackService taskBackService;
    @Autowired
    private IKafkaService kafkaService;
    @Autowired
    private IUserPointsService userPointsService;

    @ApiOperation(value = "查询列表", notes = "")
    @RequestMapping(value = "/findTaskBackList", method = RequestMethod.GET)
    public PageResult<TaskBack> findTaskExecuteBackList(@RequestParam Map<String, Object> params, @LoginUser(isFull = true) User user) {
        params.put("delFlag", CommonConstant.DEL_FLAG_0.toString());
        params.put("msgCategory", "1");
        params.put("userId", user.getId());
        return VerifyUtil.lenCheck(params.get("title"), 100) ? PageResult.failed("标题长度超过100字符！") : this.taskBackService.listData(params);
    }

    /*@ApiOperation(value = "查询列表", notes = "")
    @RequestMapping(value = "/findTaskBackList", method = RequestMethod.GET)
    @CspOperLog(description = "任务处理反馈-查询列表", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public PageResult findTaskExecuteBackList(@RequestParam Map<String, Object> params, @LoginUser(isFull = true) User user) {
        //查询当前用户信息
        user = adminService.findByUserName(user.getUserName());
        try {
            EsSearchRequest.EsSearchRequestBuilder searchRequestBuilder = EsSearchRequest.builder();
            //bool的子句
            EsRequestModel model = new EsRequestModel();
            model.setUserId(user.getId());
            model.setPage(MapUtils.getInteger(params, "page"));
            model.setLimit(MapUtils.getInteger(params, "limit"));
            model.setGtEndTime(MapUtils.getString(params, "gtEndTime"));
            String backStatus = MapUtils.getString(params, "backStatus");
            if (StringUtil.isNotNullOrEmpty(backStatus)) {
                model.setBackStatus(backStatus);
            }

            String curWeek = MapUtils.getString(params, "curWeek");
            if (StringUtil.isNotNullOrEmpty(curWeek)) {
                LocalDate date = LocalDate.now();
                model.setBeginTimestr(WPDateUtil.getStartOrEndDayOfWeek(date, true));
                model.setEndTimestr(WPDateUtil.getStartOrEndDayOfWeek(date, false));
            }

            BoolQueryBuilder boolQueryBuilder = esService.createQueryBuilder(model);

            //设置页码及每页显示条数
            searchRequestBuilder.curPage(model.getPage()).pageSize(model.getLimit());
            //添加排序
            EsSort esSort = new EsSort("publishTime.keyword", SortOrder.DESC);
            searchRequestBuilder.esSort(esSort);

            EsSearchRequest searchRequest = searchRequestBuilder.queryBuilder(boolQueryBuilder).build();
            searchRequest.setIndexName(StringUtils.isBlank(model.getIndexAlias()) ? EsSearchConfig.indexName : model.getIndexAlias());
            EsSearchResponse response = esService.search(searchRequest, EsArticleData.class);

            return PageResult.builder().count(response.getCount()).data(response.getList()).build();
        } catch (Exception e) {
            log.error("查询异常", e);
            return PageResult.failed("查询异常");
        }
    }*/

    @ApiOperation("根据id查询任务反馈")
    @GetMapping("/selectById")
    @CspOperLog(description = "根据id查询任务反馈", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result<TaskBack> selectById(String taskid, String backid) {
        TaskManage taskManage = taskManageService.getById(taskid);
        String excuteBackTable = taskManage.getExcuteBackTable();
        //rm_task_back_file_ rm_task_execute_back_
        // TaskBack entity = taskBackService.selectById("rm_task_execute_back_" + excuteBackTable, backid);
        TaskBack entity = taskBackService.selectById("rm_task_execute_back", backid);
        if (entity != null) {
            // List<TaskBackFile> fileList = taskBackService.selectFileByBackId("rm_task_back_file_" + excuteBackTable, entity.getId());
            List<TaskBackFile> fileList = taskBackService.selectFileByBackId("rm_task_back_file", entity.getId());
            if (fileList != null && fileList.size() > 0) {
                entity.setTaskBackFiles(fileList);
            }
        }

        return Result.succeedWith(entity, CodeEnum.SUCCESS.getCode(), "查询成功");
    }


    @ApiOperation("根据id查询任务反馈")
    @GetMapping("/selectByTaskAndUserId")
    @CspOperLog(description = "根据id查询任务反馈", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result<TaskBack> selectByTaskAndUserId(String taskid, @LoginUser(isFull = true) User user) {
        //查询当前用户信息
        user = adminService.findByUserName(user.getUserName());

        TaskManage taskManage = taskManageService.getById(taskid);
        String excuteBackTable = taskManage.getExcuteBackTable();
        //rm_task_back_file_ rm_task_execute_back_
        // TaskBack entity = taskBackService.selectByTaskAndUserId("rm_task_execute_back_" + excuteBackTable, taskid, user.getId());
        TaskBack entity = taskBackService.selectByTaskAndUserId("rm_task_execute_back", taskid, user.getId());
        if (entity != null) {
            // List<TaskBackFile> fileList = taskBackService.selectFileByBackId("rm_task_back_file_" + excuteBackTable, entity.getId());
            List<TaskBackFile> fileList = taskBackService.selectFileByBackId("rm_task_back_file", entity.getId());
            if (fileList != null && fileList.size() > 0) {
                entity.setTaskBackFiles(fileList);
            }
        }

        return Result.succeedWith(entity, CodeEnum.SUCCESS.getCode(), "查询成功");
    }

    @ApiOperation("根据id查询任务反馈")
    @GetMapping("/selectByTaskId")
    @CspOperLog(description = "根据id查询任务反馈", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public PageResult selectByTaskId(@RequestParam Map<String, Object> params) {
        TaskManage taskManage = taskManageService.getById(MapUtils.getString(params, "taskid"));
        if (taskManage == null) return PageResult.failed("查询失败");
        String excuteBackTable = taskManage.getExcuteBackTable();

        long curPage = MapUtils.getLong(params, "page");
        long limit = MapUtils.getLong(params, "limit");
        // params.put("excuteBackTable", "rm_task_execute_back_" + excuteBackTable);
        params.put("excuteBackTable", "rm_task_execute_back");
        Page<TaskBack> page = new Page<>(curPage, limit);
        List<TaskBack> list = taskBackService.selectByTaskId(page, params);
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

        // List<TaskBack> tasks = taskBackService.getBackCountByTaskId("rm_task_execute_back_" + excuteBackTable, taskId);
        List<TaskBack> tasks = taskBackService.getBackCountByTaskId("rm_task_execute_back", taskId);
        TaskBack entity = null;
        if (!tasks.isEmpty() && tasks.size() > 0) {
            entity = new TaskBack();
            for (TaskBack tmp : tasks) {
                if ("0".equals(tmp.getBackStatus())) {
                    entity.setTodoNum(tmp.getTmpNum());
                } else {
                    entity.setDoneNum(tmp.getTmpNum());
                }
            }
        }

        return Result.succeedWith(entity, CodeEnum.SUCCESS.getCode(), "查询成功");
    }


    @ApiOperation("新增或修改任务反馈表")
    @PostMapping("/saveOrUpdateBack")
    @CspOperLog(description = "新增或修改任务反馈表", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.ADD)
    @Transactional
    public Result<TaskBack> saveOrUpdateBack(@LoginUser(isFull = true) User user, @RequestBody TaskBack taskExecuteBack) throws Exception {
        // 网评任务执行
        TaskManage taskManage = taskManageService.getById(taskExecuteBack.getTaskId());

        // 根据任务链接获取渠道编号
        String channelCode = ChannelCodeUrlUtils.getChannelCodeByUrl(taskManage.getTaskUrl());
        if(StringUtil.isNullOrEmpty(channelCode)){
            throw new BusinessException("渠道编号为空taskId=" + taskManage.getId());
        }

        taskExecuteBack.setExcuteBackTable(taskManage.getExcuteBackTable());
        //查询当前用户信息
        user = adminService.findByUserName(user.getUserName());
        taskExecuteBack.setUser(user);

        /*Map map = new HashMap();
        map.put("type", "updateTaskBack");
        map.put("taskBack", taskExecuteBack);*/

        MessageProducer messageProducer = new MessageProducer();
        //调用MessageProducer配置好的消息方法
        SendResult sendResult = messageProducer.sendAsyncProducerMessage(MessageCodeEnum.TASK_BACK_MESSAGE_TOPTC.getCode(),
                MessageCodeEnum.TASK_BACK_MESSAGE_TAG.getCode(), "updateTaskBack", JSON.toJSONString(taskExecuteBack));
        Map<String,Object> result = new HashMap<>();
        result.put("data",sendResult);
        log.info("消息发送成功！");

        return Result.succeedWith(null, CodeEnum.SUCCESS.getCode(), "操作成功");
    }


    @ApiOperation("修改网评任务积分")
    @PostMapping("/saveOrUpdateBackScore")
    @CspOperLog(description = "修改网评任务积分", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.ADD)
    @Transactional
    public Result<TaskBack> saveOrUpdateBackScore(@LoginUser(isFull = true) User user, @RequestBody TaskBack taskBack) {
        String taskId = taskBack.getTaskId();
        TaskManage taskManage = taskManageService.getById(taskId);
        String excuteBackTable = taskManage.getExcuteBackTable();
        // 完成任务，增加积分
        // 根据任务id查询
        Map<String, Object> params = new HashMap<>();
        // params.put("excuteBackTable", "rm_task_execute_back_" + excuteBackTable);
        params.put("excuteBackTable", "rm_task_execute_back");
        params.put("taskid", taskId);
        // TaskBack taskBack = taskBackService.selectByTaskAndUserId("rm_task_execute_back_" + excuteBackTable, taskId, tasks.get(0).getUserId());
        if (taskBack != null) {
            taskBack.setScore(taskBack.getScore());
            taskBack.setUserId(taskBack.getUserId());
            // 管理员更新积分
            taskBackService.saveOrUpdateBack(taskBack, user, excuteBackTable);

            // 完成任务，增加积分
            UserPoints userPoints = new UserPoints();
            userPoints.setUserId(taskBack.getUserId());
            // 默认5分
            userPoints.setJfNum(taskBack.getScore());
            userPoints.setKind("完成网评任务");
            userPoints.setTaskId(taskBack.getTaskId());
            userPointsService.deleteByTaskId(userPoints.getTaskId(), userPoints.getUserId());

            userPoints.setRemark("完成任务，增加积分");
            userPoints.setCreateTime(new Date());
            userPoints.setCreateBy(user.getId());
            userPointsService.saveOrUpdateUserPoints(userPoints);
        }

        return Result.succeedWith(null, CodeEnum.SUCCESS.getCode(), "修改成功");
    }


}
