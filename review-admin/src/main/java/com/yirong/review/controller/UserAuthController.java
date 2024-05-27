package com.yirong.review.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import com.yirong.review.entity.UserAuth;
import com.yirong.review.service.IUserAuthService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Date;
import java.util.Map;

/**
 * 用户认证
 *
 * @author songchuanfu
 * @date 2024/04/19 16:20
 **/

@RestController
@RequestMapping({"/user_auth"})
@Api(tags = {"用户模块api"})
public class UserAuthController extends BaseController {
    private static final Logger log = LoggerFactory.getLogger(UserAuthController.class);
    @Autowired
    private IUserAuthService userAuthService;

    public UserAuthController() {
    }

    @ApiOperation("用户认证页列表查询")
    @RequestMapping(value = {"/list"}, method = {RequestMethod.GET})
    public PageResult<UserAuth> queryPageList(@RequestParam Map<String, Object> params) {
        params.put("delFlag", CommonConstant.DEL_FLAG_0.toString());
        params.put("msgCategory", "1");
        return VerifyUtil.lenCheck(params.get("title"), 100) ? PageResult.failed("标题长度超过100字符！") : this.userAuthService.listData(params);
    }

    @ApiOperation("新增或修改用户认证")
    @PostMapping({"/saveOrUpdate"})
    public Result saveOrUpdateUserAuth(@RequestBody @Valid UserAuth userAuth, @LoginUser User user) {
        userAuth.setAuthStatus("1");
        if (StringUtils.isBlank(userAuth.getId())) {
            userAuth.setCreateBy(user.getId());
            userAuth.setCreateTime(new Date());
            this.userAuthService.saveUserAuth(userAuth);
            return Result.succeed("操作成功");
        } else {
            userAuth.setUpdateBy(user.getId());
            userAuth.setUpdateTime(new Date());
            this.userAuthService.upDateUserAuth(userAuth);
            return Result.succeed("操作成功");
        }
    }

    @ApiOperation("通过id删除用户认证")
    @RequestMapping(value = {"/delete"}, method = {RequestMethod.POST})
    @CspOperLog(description = "用户认证管理-通过id删除用户认证", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.DELETE)
    public Result<UserAuth> delete(@RequestParam(name = "id", required = true) String id) {
        UserAuth userAuth = this.userAuthService.getById(id);
        if (userAuth == null) {
            return Result.failed("未找到对应实体");
        } else {
            boolean ok = this.userAuthService.removeById(userAuth);
            return ok ? Result.succeed("删除成功!") : Result.failed("删除失败!");
        }
    }

    @ApiOperation("通过id查询用户认证")
    @RequestMapping(value = {"/queryById"}, method = {RequestMethod.GET})
    public Result<UserAuth> queryById(@RequestParam(name = "id", required = true) String id) {
        QueryWrapper<UserAuth> qw = new QueryWrapper<>();
        qw.lambda().eq(UserAuth::getUserId, id);
        UserAuth userAuth = this.userAuthService.getOne(qw);
        return userAuth == null ? Result.failed("") : Result.succeed(userAuth);
    }


}
