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
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.MakeBack;
import com.yirong.review.entity.TaskExecute;
import com.yirong.review.entity.TaskFile;
import com.yirong.review.entity.MakeManage;
import com.yirong.review.es.config.EsSearchConfig;
import com.yirong.review.es.model.*;
import com.yirong.review.es.service.IEsService;
import com.yirong.review.service.IKafkaService;
import com.yirong.review.service.ITaskFileService;
import com.yirong.review.service.IMakeBackService;
import com.yirong.review.service.IMakeManageService;
import com.yirong.review.util.StringUtil;
import com.yirong.review.util.WPDateUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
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
@RequestMapping("/makeBack")
public class MakeBackController {

    @Autowired
    private IMakeManageService makeManageService;
    @Autowired
    private AbstractAdminService adminService;

    @Autowired
    private ITaskFileService taskFileService;
    @Autowired
    private IMakeBackService makeBackService;
    @Autowired
    private IEsService esService;
    @Autowired
    private IKafkaService kafkaService;

    @ApiOperation(value = "查询列表", notes = "")
    @RequestMapping(value = "/findMakeBackList", method = RequestMethod.GET)
    @CspOperLog(description = "任务处理反馈-查询列表", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public PageResult findMakeExecuteBackList(@RequestParam Map<String,Object> params, @LoginUser(isFull = true) User user) {
        //查询当前用户信息
        user = adminService.findByUserName(user.getUserName());
        try {
            return makeBackService.findMakeBackList(params, user);
        } catch (Exception e) {
            log.error("查询异常", e);
            return PageResult.failed("查询异常");
        }
    }

    /**
     *
     * @param makeid
     * @param user
     * @return
     */
    @ApiOperation("根据id查询任务反馈")
    @GetMapping("/selectByMakeAndUserId")
    @CspOperLog(description = "根据id查询任务反馈", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result<MakeBack> selectByMakeAndUserId(String makeid,@LoginUser(isFull = true) User user) {
        //查询当前用户信息
        user = adminService.findByUserName(user.getUserName());
        MakeBack entity = makeBackService.selectByMakeAndUserId(makeid,user.getId());
        if (entity != null){
            QueryWrapper<TaskFile> fileQueryWrapper = new QueryWrapper<TaskFile>();
            fileQueryWrapper.eq("task_id",entity.getId());
            List<TaskFile> list = taskFileService.list(fileQueryWrapper);
            if(list!=null&&list.size()>0){
                entity.setTaskFiles(list);
            }
        }

        return Result.succeedWith(entity, CodeEnum.SUCCESS.getCode(), "查询成功");
    }

    @ApiOperation("根据id查询任务反馈")
    @GetMapping("/selectByMakeId")
    @CspOperLog(description = "根据id查询任务反馈", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public PageResult selectByMakeId(@RequestParam Map<String, Object> params) {
        long curPage = MapUtils.getLong(params, "page");
        long limit = MapUtils.getLong(params, "limit");
        Page<MakeBack> page = new Page<>(curPage, limit);
        List<MakeBack> list = makeBackService.selectByMakeId(page,params);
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
        return PageResult.<MakeBack>builder().data(list).code(0).count(page.getTotal()).build();
    }

    @ApiOperation("根据id查询任务反馈")
    @GetMapping("/selectById")
    @CspOperLog(description = "根据id查询任务反馈", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result<MakeBack> selectById(String id) {
        MakeBack entity = makeBackService.getById(id);
        if (entity != null){
            QueryWrapper<TaskFile> fileQueryWrapper = new QueryWrapper<TaskFile>();
            fileQueryWrapper.eq("task_id",entity.getId());
            List<TaskFile> list = taskFileService.list(fileQueryWrapper);
            if(list!=null&&list.size()>0){
                entity.setTaskFiles(list);
            }
        }
        return Result.succeedWith(entity, CodeEnum.SUCCESS.getCode(), "查询成功");
    }


    @ApiOperation("新增或修改任务反馈表")
    @PostMapping("/saveOrUpdateBack")
    @CspOperLog(description = "新增或修改任务反馈表", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.ADD)
    public Result<MakeBack> saveOrUpdateBack(@LoginUser(isFull = true) User user, @RequestBody MakeBack makeExecuteBack) {

        //查询当前用户信息
        user = adminService.findByUserName(user.getUserName());
        makeBackService.saveOrUpdateBack(makeExecuteBack,user);

        return Result.succeedWith(null, CodeEnum.SUCCESS.getCode(), "修改成功");
    }

    @ApiOperation("根据id查询任务处理执行情况")
    @GetMapping("/getBackCountByMakeId")
    @CspOperLog(description = "根据id查询任务处理执行情况", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result<MakeBack> getBackCountById(String makeId) {
        List<MakeBack> tasks = makeBackService.getBackCountByMakeId(makeId);
        MakeBack entity = null;
        if (!tasks.isEmpty() && tasks.size()>0){
            entity = new MakeBack();
            for (MakeBack tmp : tasks){
                if ("0".equals(tmp.getBackStatus())){
                    entity.setTodoNum(tmp.getTmpNum());
                }else{
                    entity.setDoneNum(tmp.getTmpNum());
                }
            }
        }

        return Result.succeedWith(entity, CodeEnum.SUCCESS.getCode(), "查询成功");
    }

    @RequestMapping(value = "/getCountGroupByUnitId", method = RequestMethod.GET)
    @CspOperLog(description = "任务处理反馈-查询列表", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public PageResult getCountGroupByUnitId(@RequestParam Map<String,Object> params, @LoginUser(isFull = true) User user) {
        try {
            return makeBackService.getCountGroupByUnitId(params);
        } catch (Exception e) {
            log.error("查询异常", e);
            return PageResult.failed("查询异常");
        }
    }

}
