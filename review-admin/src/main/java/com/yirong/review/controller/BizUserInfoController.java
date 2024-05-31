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
import com.yirong.review.entity.BizUserInfo;
import com.yirong.review.service.IBizUserInfoService;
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
 * 用户信息
 *
 * @author songchuanfu
 * @date 2024年4月26日15:47:54
 **/

@RestController
@RequestMapping({"/biz_user_info"})
@Api(tags = {"用户信息模块api"})
public class BizUserInfoController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(BizUserInfoController.class);
    @Autowired
    private IBizUserInfoService BizUserInfoService;

    public BizUserInfoController() {
    }

    @ApiOperation("用户信息分页列表查询")
    @RequestMapping(value = {"/list"}, method = {RequestMethod.GET})
    @CspOperLog(description = "分页列表查询", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public PageResult<BizUserInfo> queryPageList(@RequestParam Map<String, Object> params, @LoginUser User user) {
        params.put("delFlag", CommonConstant.DEL_FLAG_0.toString());
        return VerifyUtil.lenCheck(params.get("title"), 100) ? PageResult.failed("标题长度超过100字符！") : this.BizUserInfoService.listData(params, user);
    }

    @ApiOperation("新增或修改用户信息")
    @PostMapping({"/saveOrUpdate"})
    public Result saveOrUpdateBizUserInfo(@RequestBody @Valid BizUserInfo BizUserInfo, @LoginUser User user) {
        BizUserInfo.setUserId(user.getId());
        if (StringUtils.isBlank(BizUserInfo.getId())) {
            BizUserInfo.setCreateBy(user.getId());
            BizUserInfo.setCreateTime(new Date());
            this.BizUserInfoService.saveBizUserInfo(BizUserInfo);
            return Result.succeed("操作成功");
        } else {
            BizUserInfo.setUpdateBy(user.getId());
            BizUserInfo.setUpdateTime(new Date());
            this.BizUserInfoService.upDateBizUserInfo(BizUserInfo);
            return Result.succeed("操作成功");
        }
    }

    @ApiOperation("通过id删除用户信息")
    @RequestMapping(value = {"/delete"}, method = {RequestMethod.POST})
    @CspOperLog(description = "用户信息-通过id删除用户信息", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.DELETE)
    public Result<BizUserInfo> delete(@RequestParam(name = "id", required = true) String id) {
        BizUserInfo BizUserInfo = this.BizUserInfoService.getById(id);
        if (BizUserInfo == null) {
            return Result.failed("未找到对应实体");
        } else {
            boolean ok = this.BizUserInfoService.removeById(BizUserInfo);
            return ok ? Result.succeed("删除成功!") : Result.failed("删除失败!");
        }
    }

    @ApiOperation("通过id查询用户信息")
    @RequestMapping(value = {"/queryById"}, method = {RequestMethod.GET})
    @CspOperLog(description = "用户信息-通过id查询用户信息", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public Result<BizUserInfo> queryById(@RequestParam(name = "id", required = true) String id) {
        BizUserInfo BizUserInfo = this.BizUserInfoService.getById(id);
        return BizUserInfo == null ? Result.failed("未找到对应实体") : Result.succeed(BizUserInfo);
    }


}
