package com.yirong.review.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.annotation.LoginUser;
import com.yirong.csp.common.entity.*;
import com.yirong.csp.common.enumeration.CodeEnum;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.service.AbstractAdminService;
import com.yirong.csp.common.service.IUserService;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.TaskExecute;
import com.yirong.review.entity.TaskFile;
import com.yirong.review.entity.TaskManage;
import com.yirong.review.entity.vo.ReviewOrgVo;
import com.yirong.review.service.IKafkaService;
import com.yirong.review.service.ITaskExecuteService;
import com.yirong.review.service.ITaskFileService;
import com.yirong.review.service.ITaskManageService;
import com.yirong.review.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author hmq
 * @Company 福建亿榕信息技术有限公司
 * @since 2022/4/1
 */

@Api(tags = "任务发布相关接口")
@Slf4j
@RestController
@RequestMapping("/taskManage")
public class TaskManageController {

    @Autowired
    private ITaskManageService taskManageService;

//    @Autowired
//    private RedisRepository redisRepository;

    @Autowired
    private AbstractAdminService adminService;

    @Autowired
    private IUserService userService;

    @Autowired
    private ITaskFileService taskFileService;
    @Autowired
    private ITaskExecuteService taskExecuteService;
    @Autowired
    private IKafkaService kafkaService;

    @ApiOperation(value = "查询列表", notes = "参数参照实体models rm_task_manage")
    @RequestMapping(value = "/findTaskManageList", method = RequestMethod.GET)
    @CspOperLog(description = "任务发布-查询列表", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public PageResult findTaskManageList(@RequestParam Map<String, Object> params, @LoginUser(isFull = true) User user) {
        //查询当前用户信息
        user = adminService.findByUserName(user.getUserName());
        try {
            return taskManageService.findTaskManageList(params, user);
        } catch (Exception e) {
            log.error("查询异常", e);
            return PageResult.failed("查询异常");
        }
    }

    @ApiOperation(value = "新增或修改任务发布", notes = "参数参照实体models rm_task_manage")
    @PostMapping("/saveOrUpdateTaskManage")
    @CspOperLog(description = "新增或修改任务发布", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.ADD)
    public Result<TaskManage> saveOrUpdateTaskManage(@LoginUser(isFull = true) User user, @RequestBody TaskManage taskManage) {
        //查询当前用户信息
        user = adminService.findByUserName(user.getUserName());

        TaskManage entity=taskManageService.saveOrUpdateTaskManage(taskManage,user,taskFileService);
//        List<SocialBussinessFile> list = socialBussinessFileService.findListByBusinessId(entity.getId());
//        if(list!=null&&list.size()>0){
//            entity.setList(list);
//        }
        if (entity.getPublishStatus().equals("1")) {//任务发布需要生成任务反馈表，用于统计用户是否执行反馈
            Map map = new HashMap();
            map.put("type","addTaskBack");
//            map.put("taskExecuteList",taskManage.getTaskExecutes());
            map.put("taskManage",entity);
            kafkaService.sendMsg(null,map);
        }
        return Result.succeedWith(entity, CodeEnum.SUCCESS.getCode(), "修改成功");
    }
    @ApiOperation("根据id查询任务发布")
    @GetMapping("/selectById")
    @CspOperLog(description = "根据id查询任务发布", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result<TaskManage> selectById(String id) {
        TaskManage entity = taskManageService.getById(id);
        QueryWrapper<TaskFile> fileQueryWrapper = new QueryWrapper<TaskFile>();
        fileQueryWrapper.eq("task_id",entity.getId());
        List<TaskFile> list = taskFileService.list(fileQueryWrapper);
        if(list!=null&&list.size()>0){
            entity.setTaskFiles(list);
        }

        QueryWrapper<TaskExecute> executeQueryWrapper = new QueryWrapper<TaskExecute>();
        executeQueryWrapper.eq("task_id",entity.getId());
        List<TaskExecute> taskExecuteList = taskExecuteService.list(executeQueryWrapper);
        if(taskExecuteList!=null&&taskExecuteList.size()>0){
            entity.setTaskExecutes(taskExecuteList);
        }
        return Result.succeedWith(entity, CodeEnum.SUCCESS.getCode(), "查询成功");
    }

    /**
     * 根据ID删除选题（逻辑删除）
     * @param id
     * @return
     */
    @ApiOperation("根据id删除任务发布")
    @PostMapping("/deleteById")
    @CspOperLog(description = "根据id删除任务发布", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.DELETE)
    public Result<TaskManage> deleteById(String id, @LoginUser(isFull = true) User user) {
        try {
            if (StringUtils.isBlank(id)){
                return Result.failed("操作失败，参数id不能为空");
            }
            user = adminService.findByUserName(user.getUserName());
            TaskManage taskManage = taskManageService.getById(id);
            if (taskManage != null){
                taskManage.setDelFlag("1");
                taskManage.setUpdateTime(new Date());
                taskManage.setUpdateBy(user.getId());
                taskManageService.updateById(taskManage);
            }
            return Result.succeed("删除成功");
        } catch (Exception e) {
            log.error("删除异常（" +id +"）",e);
            return Result.failed("删除异常");
        }
    }

    @ApiOperation("组织用户节点 ")
    @RequestMapping(
            value = {"/orgUserTreeDataByNode"},
            method = {RequestMethod.GET}
    )
    @CspOperLog(
            description = "机构管理-组织用户节点",
            eventType = EventTypeEnum.SYS,
            operEvent = OperEventEnum.QUERY
    )
    public Result orgUserTreeDataByNode(@RequestParam Map<String, Object> params) {
//        String pid,String roleCode
        String pid = MapUtils.getString(params,"pid");
        if (StringUtil.isNullOrEmpty(pid)){
            return Result.failed("参数pid不能为空");
        }
        String roleCode = MapUtils.getString(params,"roleCode");
        if (StringUtil.isNullOrEmpty(roleCode)){
            roleCode = "";
        }
        String roleFlag = MapUtils.getString(params,"roleFlag");

        List<Object> objects;
        if (StringUtil.isNotNullOrEmpty(roleFlag) && roleFlag.equals("1")){
            objects = this.taskManageService.userCountByRoleCode(pid);
        }else{
            objects = this.taskManageService.orgUserTreeDataByNode(pid, roleCode,true);
        }

        return Result.succeed(objects);
    }


}
