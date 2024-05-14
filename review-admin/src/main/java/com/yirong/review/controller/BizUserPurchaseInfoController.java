package com.yirong.review.controller;

import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.annotation.LoginUser;
import com.yirong.csp.common.constant.CommonConstant;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.utils.VerifyUtil;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.csp.common.web.BaseController;
import com.yirong.review.entity.BizUserPurchaseInfo;
import com.yirong.review.entity.ExchangeGoods;
import com.yirong.review.entity.UserPoints;
import com.yirong.review.entity.dto.BizUserPurchaseDeliverDTO;
import com.yirong.review.service.IBizUserPurchaseInfoService;
import com.yirong.review.service.IExchangeGoodsService;
import com.yirong.review.service.IUserPointsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 积分兑换订单管理
 *
 * @author songchuanfu
 * @date 2024年4月26日15:47:54
 **/

@RestController
@RequestMapping({"/user_purchase"})
@Api(tags = {"积分兑换订单模块api"})
public class BizUserPurchaseInfoController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(BizUserPurchaseInfoController.class);
    @Autowired
    private IBizUserPurchaseInfoService BizUserPurchaseInfoService;
    @Autowired
    private IExchangeGoodsService exchangeGoodsService;
    @Autowired
    private IUserPointsService UserPointsService;

    public BizUserPurchaseInfoController() {
    }

    @ApiOperation("积分兑换订单分页列表查询")
    @RequestMapping(value = {"/list"}, method = {RequestMethod.GET})
    @CspOperLog(description = "分页列表查询", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public PageResult<BizUserPurchaseInfo> queryPageList(@RequestParam Map<String, Object> params) {
        params.put("delFlag", CommonConstant.DEL_FLAG_0.toString());
        params.put("msgCategory", "1");
        return VerifyUtil.lenCheck(params.get("title"), 100) ? PageResult.failed("标题长度超过100字符！") : this.BizUserPurchaseInfoService.listData(params);
    }

    @ApiOperation("新增订单")
    @PostMapping({"/createOrder"})
    public Result saveOrUpdateBizUserPurchaseInfo(@RequestBody @Valid BizUserPurchaseInfo BizUserPurchaseInfo, @LoginUser User user) {
        // 当前兑换商品
        String goodsId = BizUserPurchaseInfo.getGoodsId();
        // 获取订单数量
        Integer orderNum = BizUserPurchaseInfo.getOrderNum();
        ExchangeGoods exchangeGood = exchangeGoodsService.getById(goodsId);
        if (exchangeGood != null) {
            // 获取商品库存
            Integer total = exchangeGood.getTotal();
            if (total <= 0) {
                return Result.failed("商品库存不足！");
            }
            if (orderNum > total) {
                return Result.failed("订单数量超过库存数量！");
            }
            BizUserPurchaseInfo.setGoodsCode(exchangeGood.getGoodsCode());
            BizUserPurchaseInfo.setGoodsId(goodsId);
            BizUserPurchaseInfo.setGoodsJf(exchangeGood.getGoodsJf());
            BizUserPurchaseInfo.setGoodsPrice(exchangeGood.getGoodsPrice());
            BizUserPurchaseInfo.setGoodsName(exchangeGood.getGoodsName());
            BizUserPurchaseInfo.setImgPath(exchangeGood.getImgPath());
        }
        BizUserPurchaseInfo.setUserAddress("用户地址");
        BizUserPurchaseInfo.setUserAccount(user.getFullName());
        BizUserPurchaseInfo.setCreateTime(new java.util.Date());
        // 创建订单
        this.BizUserPurchaseInfoService.saveBizUserPurchaseInfo(BizUserPurchaseInfo);

        // 扣减积分 在明细表中增加扣减记录
        UserPoints UserPoints = new UserPoints();
        // 当前兑换人id
        UserPoints.setUserId(user.getId());
        UserPoints.setJfNum(-orderNum * BizUserPurchaseInfo.getGoodsJf());
        UserPoints.setKind("兑换商品扣减");
        // 订单id
        UserPoints.setTaskId(BizUserPurchaseInfo.getId());
        UserPoints.setCreateTime(new java.util.Date());
        UserPointsService.saveOrUpdateUserPoints(UserPoints);

        return Result.succeed("操作成功");
    }

    @ApiOperation("订单管理-发货")
    @PostMapping({"/deliverGoods"})
    public Result deliverGoods(@RequestBody @Valid BizUserPurchaseDeliverDTO params, @LoginUser User user) {
        BizUserPurchaseInfo BizUserPurchaseInfo = this.BizUserPurchaseInfoService.getById(params.getUserPurchaseId());
        if (BizUserPurchaseInfo == null) {
            return Result.failed("未找到对应订单信息");
        }
        Integer shipStatus = BizUserPurchaseInfo.getShipStatus();
        if(1 == shipStatus) {
            return Result.failed("订单已发货，请勿重复操作！");
        }
        BizUserPurchaseInfo.setCourierNumber(params.getCourierNumber());
        BizUserPurchaseInfo.setCourierCompany(params.getCourierCompany());
        BizUserPurchaseInfo.setShipDate(new java.util.Date());
        BizUserPurchaseInfo.setShipStatus(1);
        this.BizUserPurchaseInfoService.upDateBizUserPurchaseInfo(BizUserPurchaseInfo);
        return Result.succeed("操作成功");
    }

    @ApiOperation("订单管理-收货")
    @PostMapping({"/receiveGoods"})
    public Result receiveGoods(@RequestBody @NotNull(message = "订单id不能为空！") String userPurchaseId, @LoginUser User user) {
        BizUserPurchaseInfo BizUserPurchaseInfo = this.BizUserPurchaseInfoService.getById(userPurchaseId);
        if (BizUserPurchaseInfo == null) {
            return Result.failed("未找到对应订单信息");
        }
        BizUserPurchaseInfo.setReceiveDate(new java.util.Date());
        BizUserPurchaseInfo.setReceiveStatus(1);
        this.BizUserPurchaseInfoService.upDateBizUserPurchaseInfo(BizUserPurchaseInfo);
        return Result.succeed("操作成功");
    }


    @ApiOperation("通过id删除积分兑换订单")
    @RequestMapping(value = {"/delete"}, method = {RequestMethod.POST})
    @CspOperLog(description = "积分兑换订单-通过id删除积分兑换订单", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.DELETE)
    public Result<BizUserPurchaseInfo> delete(@RequestParam(name = "id", required = true) String id) {
        BizUserPurchaseInfo BizUserPurchaseInfo = this.BizUserPurchaseInfoService.getById(id);
        if (BizUserPurchaseInfo == null) {
            return Result.failed("未找到对应实体");
        } else {
            boolean ok = this.BizUserPurchaseInfoService.removeById(BizUserPurchaseInfo);
            return ok ? Result.succeed("删除成功!") : Result.failed("删除失败!");
        }
    }

    @ApiOperation("通过id查询积分兑换订单")
    @RequestMapping(value = {"/queryById"}, method = {RequestMethod.GET})
    @CspOperLog(description = "积分兑换订单-通过id查询积分兑换订单", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public Result<BizUserPurchaseInfo> queryById(@RequestParam(name = "id", required = true) String id) {
        BizUserPurchaseInfo BizUserPurchaseInfo = this.BizUserPurchaseInfoService.getById(id);
        return BizUserPurchaseInfo == null ? Result.failed("未找到对应实体") : Result.succeed(BizUserPurchaseInfo);
    }


}
