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
import com.yirong.review.entity.BizChannel;
import com.yirong.review.service.IBizChannelService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * 内容栏目
 *
 * @author songchuanfu
 * @date 2024年4月26日15:47:54
 **/

@RestController
@RequestMapping({"/biz_channel"})
@Api(tags = {"内容栏目模块api"})
public class BizChannelController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(BizChannelController.class);
    @Autowired
    private IBizChannelService BizChannelService;

    public BizChannelController() {
    }

    @ApiOperation("内容栏目分页列表查询")
    @RequestMapping(value = {"/list"}, method = {RequestMethod.GET})
    @CspOperLog(description = "分页列表查询", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public PageResult<BizChannel> queryPageList(@RequestParam Map<String, Object> params) {
        params.put("delFlag", CommonConstant.DEL_FLAG_0.toString());
        params.put("msgCategory", "1");
        return VerifyUtil.lenCheck(params.get("title"), 100) ? PageResult.failed("标题长度超过100字符！") : this.BizChannelService.listData(params);
    }

    @ApiOperation("新增或修改内容栏目")
    @PostMapping({"/saveOrUpdate"})
    public Result saveOrUpdateBizChannel(@RequestBody @Valid BizChannel BizChannel, @LoginUser User user) {
        if (StringUtils.isBlank(BizChannel.getId())) {
            BizChannel.setCreateBy(user.getId());
            BizChannel.setCreateTime(new java.util.Date());
            this.BizChannelService.saveBizChannel(BizChannel);
            return Result.succeed("操作成功");
        } else {
            BizChannel.setUpdateBy(user.getId());
            BizChannel.setUpdateTime(new java.util.Date());
            this.BizChannelService.upDateBizChannel(BizChannel);
            return Result.succeed("操作成功");
        }
    }

    @ApiOperation("通过id删除内容栏目")
    @RequestMapping(value = {"/delete"}, method = {RequestMethod.POST})
    @CspOperLog(description = "内容栏目-通过id删除内容栏目", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.DELETE)
    public Result<BizChannel> delete(@RequestParam(name = "id", required = true) String id) {
        BizChannel BizChannel = this.BizChannelService.getById(id);
        if (BizChannel == null) {
            return Result.failed("未找到对应实体");
        } else {
            boolean ok = this.BizChannelService.removeById(BizChannel);
            return ok ? Result.succeed("删除成功!") : Result.failed("删除失败!");
        }
    }

    @ApiOperation("通过id查询内容栏目")
    @RequestMapping(value = {"/queryById"}, method = {RequestMethod.GET})
    @CspOperLog(description = "内容栏目-通过id查询内容栏目", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public Result<BizChannel> queryById(@RequestParam(name = "id", required = true) String id) {
        BizChannel BizChannel = this.BizChannelService.getById(id);
        return BizChannel == null ? Result.failed("未找到对应实体") : Result.succeed(BizChannel);
    }


}
