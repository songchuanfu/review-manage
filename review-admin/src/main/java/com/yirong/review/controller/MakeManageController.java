package com.yirong.review.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.annotation.LoginUser;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.enumeration.CodeEnum;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.service.AbstractAdminService;
import com.yirong.csp.common.service.IUserService;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.MakeExecute;
import com.yirong.review.entity.MakeManage;
import com.yirong.review.entity.TaskFile;
import com.yirong.review.entity.TaskManage;
import com.yirong.review.service.IMakeExecuteService;
import com.yirong.review.service.IMakeManageService;
import com.yirong.review.service.ITaskFileService;
import com.yirong.review.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author hmq
 * @Company 福建亿榕信息技术有限公司
 * @since 2022/4/1
 */

@Api(tags = "网评制作任务相关接口")
@Slf4j
@RestController
@RequestMapping("/makeManage")
public class MakeManageController {

    @Autowired
    private IMakeManageService makeManageService;

    @Autowired
    private AbstractAdminService adminService;

    @Autowired
    private IUserService userService;

    @Autowired
    private ITaskFileService taskFileService;
    @Autowired
    private IMakeExecuteService makeExecuteService;

    @ApiOperation(value = "查询列表", notes = "参数参照实体models rm_make_manage")
    @RequestMapping(value = "/findMakeManageList", method = RequestMethod.GET)
    @CspOperLog(description = "任务发布-查询列表", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public PageResult findMakeManageList(@RequestParam Map<String, Object> params, @LoginUser(isFull = true) User user) {
        //查询当前用户信息
        user = adminService.findByUserName(user.getUserName());
        try {
            return makeManageService.findMakeManageList(params, user);
        } catch (Exception e) {
            log.error("查询异常", e);
            return PageResult.failed("查询异常");
        }
    }

    @ApiOperation(value = "新增或修改任务发布", notes = "参数参照实体models rm_make_manage")
    @PostMapping("/saveOrUpdateMakeManage")
    @CspOperLog(description = "新增或修改任务发布", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.ADD)
    public Result<MakeManage> saveOrUpdateMakeManage(@LoginUser(isFull = true) User user, @RequestBody MakeManage makeManage) {
        //查询当前用户信息
        user = adminService.findByUserName(user.getUserName());

        // 发布id
        String publishId = makeManage.getPublishId();  //publishid=rm_make_manage表的id
        MakeManage entity;
        MakeManage entityPraise;
        if (StringUtil.isNotNullOrEmpty(publishId)) {
            entity = makeManageService.getById(publishId);

            // 列表发布按钮操作时，需要校验是否审核通过
            String auditStatus = entity.getAuditStatus();
            if(!"1".equals(auditStatus)) {
                // 审核不通过，不能再次发布
                return Result.failed("该任务未审核，不能发布");
            }

            QueryWrapper<TaskFile> fileQueryWrapper = new QueryWrapper<>();
            fileQueryWrapper.eq("task_id",entity.getId());
            List<TaskFile> list = taskFileService.list(fileQueryWrapper);
            if(list!=null&&list.size()>0){
                entity.setTaskFiles(list);
                List<String> uploadType = new ArrayList<>();
                for (TaskFile taskFile : list) {
                    uploadType.add(taskFile.getGroupType());
                }
                entity.setUploadType(uploadType);
            }

            QueryWrapper<MakeExecute> executeQueryWrapper = new QueryWrapper<>();
            executeQueryWrapper.eq("make_id",entity.getId());
            List<MakeExecute> makeExecuteList = makeExecuteService.list(executeQueryWrapper);
            if(makeExecuteList!=null&&makeExecuteList.size()>0){
                entity.setMakeExecutes(makeExecuteList);
            }
            // 列表页操作发布按钮时
            entityPraise=entity;
            entityPraise.setPublishStatus("1");
        }else {
            // 编辑或者新增页面，点击发布
            entityPraise=makeManage;

            /*entityPraise.setAuditBy(user.getId());
            entityPraise.setAuditStatus("1");
            entityPraise.setAuditTime(new Date());*/
        }

        entity=makeManageService.saveOrUpdateMakeManage(entityPraise,user,taskFileService);

        return Result.succeedWith(entity, CodeEnum.SUCCESS.getCode(), "发布成功");
    }
    @ApiOperation("根据id查询任务发布")
    @GetMapping("/selectById")
    @CspOperLog(description = "根据id查询任务发布", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result<MakeManage> selectById(String id) {
        MakeManage entity = makeManageService.getById(id);
        QueryWrapper<TaskFile> fileQueryWrapper = new QueryWrapper<TaskFile>();
        fileQueryWrapper.eq("task_id",entity.getId());
        List<TaskFile> list = taskFileService.list(fileQueryWrapper);
        if(list!=null&&list.size()>0){
            entity.setTaskFiles(list);
        }

        QueryWrapper<MakeExecute> executeQueryWrapper = new QueryWrapper<MakeExecute>();
        executeQueryWrapper.eq("make_id",entity.getId());
        List<MakeExecute> makeExecuteList = makeExecuteService.list(executeQueryWrapper);
        if(makeExecuteList!=null&&makeExecuteList.size()>0){
            entity.setMakeExecutes(makeExecuteList);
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
    public Result<MakeManage> deleteById(String id, @LoginUser(isFull = true) User user) {
        try {
            if (StringUtils.isBlank(id)){
                return Result.failed("操作失败，参数id不能为空");
            }
            user = adminService.findByUserName(user.getUserName());
            MakeManage makeManage = makeManageService.getById(id);
            if (makeManage != null){
                makeManage.setDelFlag("1");
                makeManage.setUpdateTime(new Date());
                makeManage.setUpdateBy(user.getId());
                makeManageService.updateById(makeManage);
            }
            return Result.succeed("删除成功");
        } catch (Exception e) {
            return Result.failed("操作失败");
        }
    }

    // 制作管理-制作任务审核
    @ApiOperation("制作管理-制作任务审核-审核")
    @PostMapping({"/auditMakeManage"})
    public Result auditMakeManage(@RequestParam @NotNull(message = "制作任务id不能为空！") String makeManageId, @LoginUser User user) {
        MakeManage MakeManage = makeManageService.getById(makeManageId);
        if (MakeManage == null) {
            return Result.failed("未找到对制作任务信息");
        }
        if("1".equals(MakeManage.getAuditStatus())) {
            return Result.failed("该条记录已经审核");
        }
        MakeManage.setAuditStatus("1");
        MakeManage.setAuditTime(new Date());
        MakeManage.setAuditBy(user.getId());
        makeManageService.updateById(MakeManage);
        return Result.succeed("审核成功");
    }
}
