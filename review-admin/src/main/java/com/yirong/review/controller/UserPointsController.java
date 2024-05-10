package com.yirong.review.controller;

import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.annotation.LoginUser;
import com.yirong.csp.common.constant.CommonConstant;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.common.utils.VerifyUtil;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.csp.common.web.BaseController;
import com.yirong.review.entity.UserPoints;
import com.yirong.review.service.IUserPointsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * 用户获得积分明细表
 *
 * @author songchuanfu
 * @date 2024年4月26日15:47:54
 **/

@RestController
@RequestMapping({"/user_points"})
@Api(tags = {"用户获得积分明细表模块api"})
public class UserPointsController extends BaseController {
    private static final Logger log = LoggerFactory.getLogger(UserPointsController.class);
    @Autowired
    private IUserPointsService UserPointsService;

    public UserPointsController() {
    }

    @ApiOperation("用户获得积分明细表分页列表查询")
    @RequestMapping(value = {"/list"}, method = {RequestMethod.GET})
    @CspOperLog(description = "分页列表查询", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public PageResult<UserPoints> queryPageList(@RequestParam Map<String, Object> params) {
        params.put("delFlag", CommonConstant.DEL_FLAG_0.toString());
        params.put("msgCategory", "1");
        return VerifyUtil.lenCheck(params.get("title"), 100) ? PageResult.failed("标题长度超过100字符！") : this.UserPointsService.listData(params);
    }

    @ApiOperation("新增或修改用户获得积分明细表")
    @PostMapping({"/saveOrUpdate"})
    public Result saveOrUpdateUserPoints(@RequestBody @Valid UserPoints UserPoints, @LoginUser User user) {
        if (StringUtils.isBlank(UserPoints.getId())) {
            UserPoints.setCreateBy(user.getId());
            UserPoints.setCreateTime(new java.util.Date());
            this.UserPointsService.saveUserPoints(UserPoints);
            return Result.succeed("操作成功");
        } else {
            UserPoints.setUpdateBy(user.getId());
            UserPoints.setUpdateTime(new java.util.Date());
            this.UserPointsService.upDateUserPoints(UserPoints);
            return Result.succeed("操作成功");
        }
    }

    @ApiOperation("通过id删除用户获得积分明细表")
    @RequestMapping(value = {"/delete"}, method = {RequestMethod.POST})
    @CspOperLog(description = "用户获得积分明细表-通过id删除用户获得积分明细表", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.DELETE)
    public Result<UserPoints> delete(@RequestParam(name = "id", required = true) String id) {
        UserPoints UserPoints = this.UserPointsService.getById(id);
        if (UserPoints == null) {
            return Result.failed("未找到对应实体");
        } else {
            boolean ok = this.UserPointsService.removeById(UserPoints);
            return ok ? Result.succeed("删除成功!") : Result.failed("删除失败!");
        }
    }

    @ApiOperation("通过id查询用户获得积分明细表")
    @RequestMapping(value = {"/queryById"}, method = {RequestMethod.GET})
    @CspOperLog(description = "用户获得积分明细表-通过id查询用户获得积分明细表", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public Result<UserPoints> queryById(@RequestParam(name = "id", required = true) String id) {
        UserPoints UserPoints = this.UserPointsService.getById(id);
        return UserPoints == null ? Result.failed("未找到对应实体") : Result.succeed(UserPoints);
    }



}
