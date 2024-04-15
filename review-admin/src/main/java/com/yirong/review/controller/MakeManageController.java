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
import com.yirong.review.entity.TaskFile;
import com.yirong.review.entity.MakeManage;
import com.yirong.review.service.IMakeExecuteService;
import com.yirong.review.service.ITaskFileService;
import com.yirong.review.service.IMakeManageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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

        MakeManage entity=makeManageService.saveOrUpdateMakeManage(makeManage,user,taskFileService);
//        List<SocialBussinessFile> list = socialBussinessFileService.findListByBusinessId(entity.getId());
//        if(list!=null&&list.size()>0){
//            entity.setList(list);
//        }
        return Result.succeedWith(entity, CodeEnum.SUCCESS.getCode(), "修改成功");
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

}
