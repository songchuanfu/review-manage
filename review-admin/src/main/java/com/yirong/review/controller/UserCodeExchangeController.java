package com.yirong.review.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import com.yirong.review.entity.UserCodeExchange;
import com.yirong.review.entity.UserPoints;
import com.yirong.review.service.IUserCodeExchangeService;
import com.yirong.review.service.IUserPointsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户商品兑换情况表
 *
 * @author songchuanfu
 * @date 2024年4月26日15:47:54
 **/

@RestController
@RequestMapping({"/user_code_exchange"})
@Api(tags = {"用户商品兑换情况表模块api"})
public class UserCodeExchangeController extends BaseController {
    private static final Logger log = LoggerFactory.getLogger(UserCodeExchangeController.class);
    @Autowired
    private IUserCodeExchangeService UserCodeExchangeService;
    @Autowired
    private IUserPointsService UserPointsService;

    public UserCodeExchangeController() {
    }

    @ApiOperation("用户商品兑换情况表分页列表查询")
    @RequestMapping(value = {"/list"}, method = {RequestMethod.GET})
    public PageResult<UserCodeExchange> queryPageList(@RequestParam Map<String, Object> params) {
        params.put("delFlag", CommonConstant.DEL_FLAG_0.toString());
        params.put("msgCategory", "1");
        return VerifyUtil.lenCheck(params.get("title"), 100) ? PageResult.failed("标题长度超过100字符！") : this.UserCodeExchangeService.listData(params);
    }

    @ApiOperation("新增记录-用户商品兑换情况")
    @PostMapping({"/putPointsExchange"})
    public Result saveOrUpdateUserCodeExchange(@RequestBody @Valid UserCodeExchange UserCodeExchange, @LoginUser User user) {
        if (StringUtils.isBlank(UserCodeExchange.getId())) {
            UserCodeExchange.setCreateBy(user.getId());
            UserCodeExchange.setCreateTime(new java.util.Date());
            this.UserCodeExchangeService.saveUserCodeExchange(UserCodeExchange);
            return Result.succeed("操作成功");
        } else {
            UserCodeExchange.setUpdateBy(user.getId());
            UserCodeExchange.setUpdateTime(new java.util.Date());
            this.UserCodeExchangeService.upDateUserCodeExchange(UserCodeExchange);
            return Result.succeed("操作成功");
        }
    }

    @ApiOperation("通过id删除用户商品兑换情况表")
    @RequestMapping(value = {"/delete"}, method = {RequestMethod.POST})
    @CspOperLog(description = "用户商品兑换情况表-通过id删除用户商品兑换情况表", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.DELETE)
    public Result<UserCodeExchange> delete(@RequestParam(name = "id", required = true) String id) {
        UserCodeExchange UserCodeExchange = this.UserCodeExchangeService.getById(id);
        if (UserCodeExchange == null) {
            return Result.failed("未找到对应实体");
        } else {
            boolean ok = this.UserCodeExchangeService.removeById(UserCodeExchange);
            return ok ? Result.succeed("删除成功!") : Result.failed("删除失败!");
        }
    }

    @ApiOperation("通过id查询用户商品兑换情况表")
    @RequestMapping(value = {"/queryById"}, method = {RequestMethod.GET})
    public Result<UserCodeExchange> queryById(@RequestParam(name = "id", required = true) String id) {
        UserCodeExchange UserCodeExchange = this.UserCodeExchangeService.getById(id);
        return UserCodeExchange == null ? Result.failed("未找到对应实体") : Result.succeed(UserCodeExchange);
    }

    /*@ApiOperation("积分管理")
    @RequestMapping(value = {"/userPointManage"}, method = {RequestMethod.GET})
    public Result<UserPoints> userPointManage(@RequestParam(name = "userId") String userId) {
        List<UserPoints> userPointsList = UserPointsService.list(new LambdaQueryWrapper<UserPoints>().eq(UserPoints::getUserId, userId));
        // 使用Stream API进行分组和求和
        Map<String, Integer> totalPointsByUserId = userPointsList.stream()
                .collect(Collectors.groupingBy(
                        UserPoints::getUserId, // 按userId分组
                        Collectors.summingInt(UserPoints::getJfNum) // 计算每个组的总积分
                ));
        log.info("totalPointsByUserId: " + totalPointsByUserId);
        return null;
    }*/

}
