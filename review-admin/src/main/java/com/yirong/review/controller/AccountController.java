package com.yirong.review.controller;


import com.alibaba.fastjson.JSONObject;
import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.annotation.LoginUser;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.enumeration.CodeEnum;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.pwdEncoder.SMUtilService;
import com.yirong.csp.common.service.AbstractAdminService;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.Account;
import com.yirong.review.entity.Channel;
import com.yirong.review.enumration.channelCodeEnum;
import com.yirong.review.service.IAccountService;
import com.yirong.review.service.IChannelService;
import com.yirong.review.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Map;

/**
 * @author hmq
 * @Company 福建亿榕信息技术有限公司
 * @since 2022/5/31
 */

@Api(tags = "渠道配置相关接口")
@Slf4j
@RestController
@RequestMapping("/task/account")
public class AccountController {

    @Autowired
    private IAccountService accountService;

//    @Autowired
//    private RedisRepository redisRepository;

    @Autowired
    private AbstractAdminService adminService;
    @Autowired
    private SMUtilService passwordEncoder;


    @ApiOperation(value = "查询列表", notes = "")
    @RequestMapping(value = "/findAccountList", method = RequestMethod.GET)
    @CspOperLog(description = "渠道配置-查询列表", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public PageResult findAccountList(@RequestParam Map<String, Object> params, @LoginUser(isFull = true) User user) {
        //查询当前用户信息
        user = adminService.findByUserName(user.getUserName());
        try {
            return accountService.findAccountList(params, user);
        } catch (Exception e) {
            log.error("查询异常", e);
            return PageResult.failed("查询异常");
        }
    }

    @ApiOperation(value = "新增或修改", notes = "")
    @PostMapping("/saveOrUpdateAccount")
    @CspOperLog(description = "新增或修改渠道配置", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.ADD)
    public Result<Account> saveOrUpdateAccount(@LoginUser(isFull = true) User user, Account account) {
        //查询当前用户信息
        user = adminService.findByUserName(user.getUserName());
        try {
            Result result=accountService.saveOrUpdateAccount(account,user);
            return result;
        }catch (Exception e){
            log.error("保存异常（" +account.getAccountName() +"）",e);
            return Result.failed("保存异常");
        }
    }
    @ApiOperation("根据id查询账号")
    @GetMapping("/selectById")
    @CspOperLog(description = "根据id查询账号", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.QUERY)
    public Result<Account> selectById(String id) {
        Account entity = accountService.getById(id);
        if (StringUtils.isNotBlank(entity.getAccountName())) {
            try {
                entity.setAccountNameNoTM(entity.getAccountName());
                String tmp_accountName = passwordEncoder.sm2Decrypt(entity.getAccountName());
                entity.setAccountName(passwordEncoder.sm2BEncrypt(StringUtil.replaceStr(tmp_accountName)));

            }catch (Exception e) {
                log.error("账号管理-selectById-账号解密-异常",e);
            }
        }

        if (StringUtils.isNotBlank(entity.getAccountPwd())) {
            try {
                entity.setAccountPwdNoTM(entity.getAccountPwd());
                String tmp_accountPwd = passwordEncoder.sm2Decrypt(entity.getAccountPwd());
                entity.setAccountPwd(passwordEncoder.sm2BEncrypt(StringUtil.replaceStr(tmp_accountPwd)));

            }catch (Exception e) {
                log.error("账号管理-selectByIdt-密码解密-异常",e);
            }
        }

        if (StringUtils.isNotBlank(entity.getAccessToken())) {
            String channelCode = entity.getChannelCode();
            if (channelCode.equals(channelCodeEnum.TENGXUNNEWS.getCode())){//腾讯新闻
                String accessToken = entity.getAccessToken();
                JSONObject jsonObject = JSONObject.parseObject(accessToken);
                entity.setQq_openid(jsonObject.getString("qq_openid"));
                entity.setQq_access_token(jsonObject.getString("qq_access_token"));
            }else if (channelCode.equals(channelCodeEnum.BAIDUTIEBA.getCode())){//百度贴吧
                String accessToken = entity.getAccessToken();
                JSONObject jsonObject = JSONObject.parseObject(accessToken);
                entity.setStoken(jsonObject.getString("stoken"));
                entity.setBduss(jsonObject.getString("bduss"));
            }
        }
        return Result.succeedWith(entity, CodeEnum.SUCCESS.getCode(), "查询成功");
    }

    /**
     * 根据ID删除渠道（逻辑删除）
     * @param id
     * @return
     */
    @ApiOperation("根据id删除渠道")
    @PostMapping("/deleteById")
    @CspOperLog(description = "根据id删除渠道", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.DELETE)
    public Result<Account> deleteById(String id, @LoginUser(isFull = true) User user) {
        try {
            if (StringUtils.isBlank(id)){
                return Result.failed("操作失败，参数id不能为空");
            }
            user = adminService.findByUserName(user.getUserName());
            Account account = accountService.getById(id);
            if (account != null){
                account.setDelStatus("1");
                account.setUpdateTime(new Date());
                account.setUpdateBy(user.getId());
                accountService.updateById(account);
            }
            return Result.succeed("删除成功");
        } catch (Exception e) {
            log.error("删除异常（" +id +"）",e);
            return Result.failed("删除异常");
        }
    }
}
