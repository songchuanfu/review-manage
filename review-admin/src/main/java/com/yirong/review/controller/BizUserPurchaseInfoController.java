package com.yirong.review.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yirong.csp.admin.service.IAnnouncementService;
import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.annotation.LoginUser;
import com.yirong.csp.common.constant.CommonConstant;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.service.AbstractAdminService;
import com.yirong.csp.common.utils.VerifyUtil;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.csp.common.web.BaseController;
import com.yirong.review.entity.BizUserInfo;
import com.yirong.review.entity.BizUserPurchaseInfo;
import com.yirong.review.entity.ExchangeGoods;
import com.yirong.review.entity.UserPoints;
import com.yirong.review.entity.dto.BizUserPurchaseDeliverDTO;
import com.yirong.review.service.IBizUserInfoService;
import com.yirong.review.service.IBizUserPurchaseInfoService;
import com.yirong.review.service.IExchangeGoodsService;
import com.yirong.review.service.IUserPointsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.beans.Transient;
import java.util.List;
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
    @Autowired
    private IAnnouncementService announcementService;
    @Autowired
    private IBizUserInfoService bizUserInfoService;

    @Autowired
    private AbstractAdminService adminService;
    public BizUserPurchaseInfoController() {
    }

    @ApiOperation("订单管理")
    @RequestMapping(value = {"/list"}, method = {RequestMethod.GET})
    @CspOperLog(description = "订单管理分页列表查询", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public PageResult<BizUserPurchaseInfo> queryPageList(@RequestParam Map<String, Object> params) {
        params.put("delFlag", CommonConstant.DEL_FLAG_0.toString());
        params.put("msgCategory", "1");
        return VerifyUtil.lenCheck(params.get("title"), 100) ? PageResult.failed("标题长度超过100字符！") : this.BizUserPurchaseInfoService.listData(params);
    }

    @ApiOperation("我的订单")
    @RequestMapping(value = {"/myOrderList"}, method = {RequestMethod.GET})
    @CspOperLog(description = "我的订单分页列表查询", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public PageResult<BizUserPurchaseInfo> myOrderList(@RequestParam Map<String, Object> params, @LoginUser User user) {
        params.put("delFlag", CommonConstant.DEL_FLAG_0.toString());
        params.put("userId", user.getId());
        return VerifyUtil.lenCheck(params.get("title"), 100) ? PageResult.failed("标题长度超过100字符！") : this.BizUserPurchaseInfoService.listData(params);
    }


    @ApiOperation("新增订单")
    @PostMapping({"/createOrder"})
    @CspOperLog(description = "新增订单", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.ADD)
    @Transactional(rollbackFor = Exception.class)
    public Result saveOrUpdateBizUserPurchaseInfo(@RequestBody @Valid BizUserPurchaseInfo BizUserPurchaseInfo, @LoginUser User user) {
        // 当前兑换商品
        String goodsId = BizUserPurchaseInfo.getGoodsId();
        // 获取订单数量
        Integer orderNum = BizUserPurchaseInfo.getOrderNum();
        ExchangeGoods exchangeGood = exchangeGoodsService.getById(goodsId);

        if (exchangeGood == null) {
            return Result.failed("兑换商品不存在");
        }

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

        // 需要总积分
        Integer scoreTotal = orderNum * BizUserPurchaseInfo.getGoodsJf();
        // 校验用户积分是否足够
        Integer scoreUser = queryUserScore(user.getId());
        if(scoreUser < scoreTotal) {
            return Result.failed("积分不足,无法兑换");
        }

        user = adminService.findByUserName(user.getUserName());
        // 获取用户地址
//        BizUserInfo bizUserInfo = bizUserInfoService.getOne(new LambdaQueryWrapper<BizUserInfo>().eq(BizUserInfo::getUserId, BizUserPurchaseInfo.getUserAddressId()));
        BizUserInfo bizUserInfo = bizUserInfoService.getOne(new QueryWrapper<BizUserInfo>().eq("user_id", user.getId()));
        if (bizUserInfo == null) {
            return Result.failed("用户地址不存在");
        }
        BizUserPurchaseInfo.setUserAddress(bizUserInfo.getUserAddress());
        BizUserPurchaseInfo.setUserAccount(user.getFullName());
        BizUserPurchaseInfo.setUserId(user.getId());
        BizUserPurchaseInfo.setCreateTime(new java.util.Date());
        // 创建订单
        this.BizUserPurchaseInfoService.saveBizUserPurchaseInfo(BizUserPurchaseInfo);


        // 扣减积分
        /*1.查UserPoints查出当前用户所有积分is_change=0 and  xfjf_num!=null and xfjf_num<jf_num的集合
         * 2.遍历集合先判断xfjf_num是否有数值，与需要的积分做比较
         * */
        List<UserPoints> UserScoreList=UserPointsService.queryUserScoreList(user.getId()); //查询所有未兑换的积分列表
        for (UserPoints points : UserScoreList) {
            if(points.getXfjfNum()!=0){
                scoreTotal=scoreTotal-(points.getJfNum()-points.getXfjfNum());
                if(scoreTotal<0){ //总分小于0
                    points.setXfjfNum(scoreTotal+points.getXfjfNum());
                    UserPointsService.saveOrUpdateUserPoints(points);
                    break;
                }else{
                    points.setXfjfNum(points.getJfNum());
                    points.setIsExchange(1);
                }
            }else{
                scoreTotal= scoreTotal-points.getJfNum();
                if(scoreTotal<0){
                    points.setXfjfNum(scoreTotal+points.getJfNum());
                    UserPointsService.saveOrUpdateUserPoints(points);
                    break;
                }
                points.setXfjfNum(points.getJfNum());
                points.setIsExchange(1);
            }
            UserPointsService.saveOrUpdateUserPoints(points);
        }



        // 扣减积分 在明细表中增加扣减记录（为了查询收入支出判断jf_num的正负）
        UserPoints userPoints = new UserPoints();
        // 当前兑换人id
        userPoints.setUserId(user.getId());
        userPoints.setJfNum(-orderNum * BizUserPurchaseInfo.getGoodsJf());
        userPoints.setIsExchange(2);//0积分未兑换  1积分已兑换  2 代表是支出
        userPoints.setKind("兑换商品扣减");
        // 订单id
        userPoints.setTaskId(BizUserPurchaseInfo.getId());
        userPoints.setCreateTime(new java.util.Date());
        userPoints.setCreateBy(user.getId());
        userPoints.setRemark("兑换商品，扣减积分");
        UserPointsService.saveOrUpdateUserPoints(userPoints);

        // 下发系统消息通知
        String fromUser = BizUserPurchaseInfo.getUserId();
        String toUser = BizUserPurchaseInfo.getUserId();
        String title = "商品兑换成功通知";
        String msgContent = "您用了" + scoreTotal + "积分商品兑换成功";
        announcementService.sendAnnouncement(BizUserPurchaseInfo.getId(), user.getId(), fromUser, toUser, title, msgContent);

        return Result.succeed("操作成功");
    }

    @ApiOperation("订单管理-发货")
    @PostMapping({"/deliverGoods"})
    public Result deliverGoods(@RequestBody @Valid BizUserPurchaseDeliverDTO params, @LoginUser User user) {
        BizUserPurchaseInfo bizUserPurchaseInfo = this.BizUserPurchaseInfoService.getById(params.getUserPurchaseId());
        if (bizUserPurchaseInfo == null) {
            return Result.failed("未找到对应订单信息");
        }
        Integer shipStatus = bizUserPurchaseInfo.getShipStatus();
        if(1 == shipStatus) {
            return Result.failed("订单已发货，请勿重复操作！");
        }
        bizUserPurchaseInfo.setCourierNumber(params.getCourierNumber());
        bizUserPurchaseInfo.setCourierCompany(params.getCourierCompany());
        bizUserPurchaseInfo.setShipDate(new java.util.Date());
        bizUserPurchaseInfo.setShipStatus(1);
        this.BizUserPurchaseInfoService.upDateBizUserPurchaseInfo(bizUserPurchaseInfo);

        // 下发系统消息通知
        String fromUser = bizUserPurchaseInfo.getUserId();
        String toUser = bizUserPurchaseInfo.getUserId();
        String title = "商品发货通知";
        String msgContent = "您有包裹即将发出";
        announcementService.sendAnnouncement(bizUserPurchaseInfo.getId(), user.getId(), fromUser, toUser, title, msgContent);
        return Result.succeed("操作成功");
    }

    @ApiOperation("订单管理-收货")
    @PostMapping({"/receiveGoods"})
    public Result receiveGoods(@RequestBody @NotNull(message = "订单id不能为空！") String userPurchaseId, @LoginUser User user) {
        BizUserPurchaseInfo bizUserPurchaseInfo = this.BizUserPurchaseInfoService.getById(userPurchaseId);
        if (bizUserPurchaseInfo == null) {
            return Result.failed("未找到对应订单信息");
        }
        bizUserPurchaseInfo.setReceiveDate(new java.util.Date());
        bizUserPurchaseInfo.setReceiveStatus(1);
        this.BizUserPurchaseInfoService.upDateBizUserPurchaseInfo(bizUserPurchaseInfo);
        return Result.succeed("操作成功");
    }


    @ApiOperation("通过id删除积分兑换订单")
    @RequestMapping(value = {"/delete"}, method = {RequestMethod.POST})
    @CspOperLog(description = "积分兑换订单-通过id删除积分兑换订单", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.DELETE)
    public Result<BizUserPurchaseInfo> delete(@RequestParam(name = "id", required = true) String id) {
        BizUserPurchaseInfo bizUserPurchaseInfo = this.BizUserPurchaseInfoService.getById(id);
        if (bizUserPurchaseInfo == null) {
            return Result.failed("未找到对应实体");
        } else {
            boolean ok = this.BizUserPurchaseInfoService.removeById(bizUserPurchaseInfo);
            return ok ? Result.succeed("删除成功!") : Result.failed("删除失败!");
        }
    }

    @ApiOperation("通过id查询积分兑换订单")
    @RequestMapping(value = {"/queryById"}, method = {RequestMethod.GET})
    @CspOperLog(description = "积分兑换订单-通过id查询积分兑换订单", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public Result<BizUserPurchaseInfo> queryById(@RequestParam(name = "id", required = true) String id) {
        BizUserPurchaseInfo bizUserPurchaseInfo = this.BizUserPurchaseInfoService.getById(id);
        return bizUserPurchaseInfo == null ? Result.failed("未找到对应实体") : Result.succeed(bizUserPurchaseInfo);
    }

    @ApiOperation("查询用户积分")
    @RequestMapping(value = {"/queryUserScore"}, method = {RequestMethod.GET})
    @CspOperLog(description = "分页列表查询", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public Integer queryUserScore (String userId) {
        return UserPointsService.queryUserScore(userId);
    }

}
