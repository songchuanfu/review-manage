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
import com.yirong.review.entity.ExchangeGoods;
import com.yirong.review.entity.ExchangeGoodsFile;
import com.yirong.review.service.IExchangeGoodsFileService;
import com.yirong.review.service.IExchangeGoodsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 兑换积分商品表
 *
 * @author songchuanfu
 * @date 2024年4月26日15:47:54
 **/

@RestController
@RequestMapping({"/exchange_goods"})
@Api(tags = {"兑换积分商品表模块api"})
public class ExchangeGoodsController extends BaseController {
    private static final Logger log = LoggerFactory.getLogger(ExchangeGoodsController.class);
    @Autowired
    private IExchangeGoodsService ExchangeGoodsService;
    @Autowired
    private IExchangeGoodsFileService ExchangeGoodsFileService;

    public ExchangeGoodsController() {
    }

    @ApiOperation("兑换积分商品表分页列表查询")
    @RequestMapping(value = {"/list"}, method = {RequestMethod.GET})
    @CspOperLog(description = "分页列表查询", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public PageResult<ExchangeGoods> queryPageList(@RequestParam Map<String, Object> params) {
        params.put("delFlag", CommonConstant.DEL_FLAG_0.toString());
        params.put("msgCategory", "1");
        return VerifyUtil.lenCheck(params.get("title"), 100) ? PageResult.failed("标题长度超过100字符！") : this.ExchangeGoodsService.listData(params);
    }

    @ApiOperation("新增或修改兑换积分商品表")
    @PostMapping({"/saveOrUpdate"})
    public Result saveOrUpdateExchangeGoods(@RequestBody @Valid ExchangeGoods ExchangeGoods, @LoginUser User user) {
        if (StringUtils.isBlank(ExchangeGoods.getId())) {
            ExchangeGoods.setCreateBy(user.getId());
            ExchangeGoods.setCreateTime(new java.util.Date());
            this.ExchangeGoodsService.saveExchangeGoods(ExchangeGoods);
            return Result.succeed("操作成功");
        } else {
            ExchangeGoods.setUpdateBy(user.getId());
            ExchangeGoods.setUpdateTime(new java.util.Date());
            this.ExchangeGoodsService.upDateExchangeGoods(ExchangeGoods);
            return Result.succeed("操作成功");
        }
    }

    @ApiOperation("通过id删除兑换积分商品表")
    @RequestMapping(value = {"/delete"}, method = {RequestMethod.POST})
    @CspOperLog(description = "兑换积分商品表管理-通过id删除兑换积分商品表", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.DELETE)
    public Result<ExchangeGoods> delete(@RequestParam(name = "id", required = true) String id) {
        ExchangeGoods ExchangeGoods = this.ExchangeGoodsService.getById(id);
        if (ExchangeGoods == null) {
            return Result.failed("未找到对应实体");
        } else {
            boolean ok = this.ExchangeGoodsService.removeById(ExchangeGoods);
            if (ok) {
                ExchangeGoodsFileService.deleteFile(ExchangeGoods.getId());
            }
            return ok ? Result.succeed("删除成功!") : Result.failed("删除失败!");
        }
    }

    @ApiOperation("通过id查询兑换积分商品表")
    @RequestMapping(value = {"/queryById"}, method = {RequestMethod.GET})
    @CspOperLog(description = "兑换积分商品表管理-通过id查询兑换积分商品表", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public Result<ExchangeGoods> queryById(@RequestParam(name = "id", required = true) String id) {
        ExchangeGoods ExchangeGoods = this.ExchangeGoodsService.getById(id);

        QueryWrapper<ExchangeGoodsFile> fileQueryWrapper = new QueryWrapper<>();
        fileQueryWrapper.eq("ex_goods_id",ExchangeGoods.getId());
        List<ExchangeGoodsFile> list = ExchangeGoodsFileService.list(fileQueryWrapper);
        if(list!=null&&list.size()>0){
            ExchangeGoods.setExchangeGoodsFile(list);
        }
        return ExchangeGoods == null ? Result.failed("未找到对应实体") : Result.succeed(ExchangeGoods);
    }


}
