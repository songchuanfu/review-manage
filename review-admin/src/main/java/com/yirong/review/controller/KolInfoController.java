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
import com.yirong.review.entity.KolInfo;
import com.yirong.review.service.IKolInfoService;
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
 * KOL信息管理
 *
 * @author songchuanfu
 * @date 2024年4月26日15:47:54
 **/

@RestController
@RequestMapping({"/kol_info"})
@Api(tags = {"KOL信息模块api"})
public class KolInfoController extends BaseController {
    private static final Logger log = LoggerFactory.getLogger(KolInfoController.class);
    @Autowired
    private IKolInfoService kolInfoService;

    public KolInfoController() {
    }

    @ApiOperation("KOL信息分页列表查询")
    @RequestMapping(value = {"/list"}, method = {RequestMethod.GET})
    @CspOperLog(description = "分页列表查询", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public PageResult<KolInfo> queryPageList(@RequestParam Map<String, Object> params) {
        params.put("delFlag", CommonConstant.DEL_FLAG_0.toString());
        params.put("msgCategory", "1");
        return VerifyUtil.lenCheck(params.get("title"), 100) ? PageResult.failed("标题长度超过100字符！") : this.kolInfoService.listData(params);
    }

    @ApiOperation("新增或修改KOL信息")
    @PostMapping({"/saveOrUpdate"})
    public Result saveOrUpdateKolInfo(@RequestBody @Valid KolInfo kolInfo, @LoginUser User user) {
        if (StringUtils.isBlank(kolInfo.getId())) {
            kolInfo.setCreateBy(user.getId());
            kolInfo.setCreateTime(new Date());
            this.kolInfoService.saveKolInfo(kolInfo);
            return Result.succeed("操作成功");
        } else {
            kolInfo.setUpdateBy(user.getId());
            kolInfo.setUpdateTime(new Date());
            this.kolInfoService.upDateKolInfo(kolInfo);
            return Result.succeed("操作成功");
        }
    }

    @ApiOperation("通过id删除KOL信息")
    @RequestMapping(value = {"/delete"}, method = {RequestMethod.POST})
    @CspOperLog(description = "KOL信息管理-通过id删除KOL信息", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.DELETE)
    public Result<KolInfo> delete(@RequestParam(name = "id", required = true) String id) {
        KolInfo kolInfo = this.kolInfoService.getById(id);
        if (kolInfo == null) {
            return Result.failed("未找到对应实体");
        } else {
            boolean ok = this.kolInfoService.removeById(kolInfo);
            return ok ? Result.succeed("删除成功!") : Result.failed("删除失败!");
        }
    }

    @ApiOperation("通过id查询KOL信息")
    @RequestMapping(value = {"/queryById"}, method = {RequestMethod.GET})
    @CspOperLog(description = "KOL信息管理-通过id查询KOL信息", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public Result<KolInfo> queryById(@RequestParam(name = "id", required = true) String id) {
        KolInfo kolInfo = this.kolInfoService.getById(id);
        return kolInfo == null ? Result.failed("未找到对应实体") : Result.succeed(kolInfo);
    }


}
