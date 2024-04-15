package com.yirong.review.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.pwdEncoder.SMUtilService;
import com.yirong.csp.common.service.impl.BaseServiceImpl;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.common.utils.encrypt.SM2Util;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.dao.AccountDao;
import com.yirong.review.domain.dto.OauthDTO;
import com.yirong.review.entity.Account;
import com.yirong.review.entity.TaskManage;
import com.yirong.review.enumration.AccountCallbackTypeEnum;
import com.yirong.review.enumration.channelCodeEnum;
import com.yirong.review.exception.ErrorCodeException;
import com.yirong.review.service.IAccountService;
import com.yirong.review.util.StringUtil;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import static com.baomidou.mybatisplus.core.toolkit.ObjectUtils.isNotNull;


@Service
public class AccountServiceImpl extends BaseServiceImpl<AccountDao, Account> implements IAccountService {

    @Value("${csp.sm.sm2PrivateKey}")
    private String sm2PrivateKey;
    @Autowired
    private SMUtilService passwordEncoder;

    @Override
    public PageResult findAccountList(Map<String, Object> params, User user) throws Exception {
//        params.put("province",user.getProvince());
//        params.put("city",user.getCity());
//        params.put("unitId",user.getCompanyId());
        params.put("delStatus",'0');
        params.put("createBy",user.getId());
        long curPage = MapUtils.getLong(params, "page");
        long limit = MapUtils.getLong(params, "limit");

        Page<Account> page = new Page<>(curPage, limit);
        List<Account> list = this.baseMapper.findAccountList(page, params);
        if(list != null && list.size()>0){
            for (Account entity : list){
                if (StringUtils.isNotBlank(entity.getAccountName())) {
                    try {
                        entity.setAccountNameNoTM(entity.getAccountName());
                        String tmp_accountName = passwordEncoder.sm2Decrypt(entity.getAccountName());
                        entity.setAccountName(passwordEncoder.sm2BEncrypt(StringUtil.replaceStr(tmp_accountName)));

                    }catch (Exception e) {
                        log.error("账号管理-查询列表findAccountList-账号解密-异常",e);
                    }
                }

                if (StringUtils.isNotBlank(entity.getAccountPwd())) {
                    try {
                        entity.setAccountPwdNoTM(entity.getAccountPwd());
                        String tmp_accountPwd = passwordEncoder.sm2Decrypt(entity.getAccountPwd());
                        entity.setAccountPwd(passwordEncoder.sm2BEncrypt(StringUtil.replaceStr(tmp_accountPwd)));

                    }catch (Exception e) {
                        log.error("账号管理-查询列表findAccountList-密码解密-异常",e);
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
            }
        }
        return PageResult.<Account>builder().data(list).code(0).count(page.getTotal()).build();
    }

    @Override
    public Result saveOrUpdateAccount(Account account, User user) throws Exception {
//        String decName = "", decPwd = "";
//        try {
//            if (StringUtils.isNotEmpty(account.getAccountName())) {
//                decName = SM2Util.decryptData(sm2PrivateKey, account.getAccountName());
//            }
//            if (StringUtils.isNotEmpty(account.getAccountPwd())) {
//                decPwd = SM2Util.decryptData(sm2PrivateKey, account.getAccountPwd());
//            }
//        } catch (Exception e) {
//            //e.printStackTrace();
//            log.error("请输入正确的账号和秘钥save：",e);
//            return Result.failed("请输入正确的账号和秘钥");
//        }

        //根据不同的认证进行检验，如果检验不能过则直接返回
        Result result = checkOauthDTO(account);
        if (result.getCode() == 1) {
            return result;
        }

        if (StringUtils.isEmpty(account.getId())) {
            // 判断账号名是否是唯一
            QueryWrapper<Account> query = new QueryWrapper<Account>();
            query.eq("del_status", "0");
            query.eq("province", user.getProvince());
            query.eq("account_nick", account.getAccountNick());
            //一个渠道不能有相同的账号，但不同渠道可能存在相同的账号
            query.eq("channel_code", account.getChannelCode());
            List<Account> list = this.baseMapper.selectList(query);
            if(list != null && list.size() > 0){
                return Result.failed("账号已存在");
            }
/*            for (Account account2 : list) {
                try {
                    if (decName.equals(SM2Util.decryptData(sm2PrivateKey, account2.getAccountName()))) {
                        return Result.failed("账号已存在");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    return Result.failed("请输入正确的账号和秘钥");
                }
            }*/
            account.setCreateBy(user.getId());
            account.setCreateName(user.getFullName());
            account.setCreateTime(new Date());

            // 网省名称
            account.setProvinceName(user.getProvinceName());
            account.setProvince(user.getProvince());
            // 市名称
            account.setCityName(user.getCityName());
            account.setCity(user.getCity());
            // 县名称
            account.setCountryName(user.getCountryName());
            account.setCountry(user.getCountry());
            //业务的单位
            account.setUnitId(user.getCompanyId());
            account.setUnitName(user.getCompanyName());
            account.setDeptId(user.getOrgId());
            account.setDeptName(user.getOrgName());

            account.setDelStatus("0");
            account.setStatus("2");
            this.baseMapper.insert(account);
        } else {
            account.setUpdateBy(user.getId());
            account.setUpdateName(user.getFullName());
            account.setUpdateTime(new Date());
            this.baseMapper.updateById(account);
            account = this.baseMapper.selectById(account.getId());
//            try {
//                if (StringUtils.isNotEmpty(account.getAccountName())) {
//                    decName = SM2Util.decryptData(sm2PrivateKey, account.getAccountName());
//                }
//                if (StringUtils.isNotEmpty(account.getAccountPwd())) {
//                    decPwd = SM2Util.decryptData(sm2PrivateKey, account.getAccountPwd());
//                }
//            } catch (Exception e) {
////                e.printStackTrace();
//                log.error("请输入正确的账号和秘钥save：",e);
//                return Result.failed("请输入正确的账号和秘钥");
//            }
        }
//        if (StringUtils.isNotEmpty(decName)) {
//            account.setAccountName(replaceStr(decName));
//        }
//        if (StringUtils.isNotEmpty(decPwd)) {
//            account.setAccountPwd(replaceStr(decPwd));
//        }
        return Result.succeed(account, "保存成功!");
    }



    /**
     * 是否是手工回调
     * @param accountType 如果是1自动回调，2手工回调
     * @return 如果是手工回调返回true
     */
    public boolean isManualCallback(int accountType){
        return accountType == AccountCallbackTypeEnum.MANUAL_CALLBACK.getCode();
    }

//============= 解析认证返回信息json==============
    public Result checkOauthDTO(Account account) {
        //如果是手工获取则要先解析参数
        if (account.getAccountType() == AccountCallbackTypeEnum.NOT_CALLBACK.getCode()){
            return Result.succeed("无需检验");
        }


        if (account.getChannelCode().equals(channelCodeEnum.THEPAPERNEWS.getCode())){//澎湃新闻 浏览器F12手动复制token
            String oauthResult = account.getOauthResult();
            if (StringUtils.isBlank(oauthResult)) {
                return Result.failed("认证数据不能为空");
            }

            //组装json格式，便于自动评论调用
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("tpLogTok",oauthResult.trim());
            jsonObject.put("PAPER_WWW_LOGIN","1");
            account.setAccessToken(jsonObject.toJSONString());
        }else if (account.getChannelCode().equals(channelCodeEnum.WANGYINEWS.getCode())
            || account.getChannelCode().equals(channelCodeEnum.TOUTIAO.getCode())){//网易新闻、今日头条 浏览器F12手动复制token
            String oauthResult = account.getOauthResult();
            if (StringUtils.isBlank(oauthResult)) {
                return Result.failed("认证数据不能为空");
            }
            account.setAccessToken(oauthResult);
        }else if (account.getChannelCode().equals(channelCodeEnum.TENGXUNNEWS.getCode())){//腾讯新闻 浏览器F12手动复制token
            String qq_openid = account.getQq_openid();
            String qq_access_token = account.getQq_access_token();
            if (StringUtils.isBlank(qq_openid)) {
                return Result.failed("openid不能为空");
            }
            if (StringUtils.isBlank(qq_access_token)) {
                return Result.failed("access_token不能为空");
            }

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("qq_openid",qq_openid.trim());
            jsonObject.put("qq_access_token",qq_access_token.trim());
            jsonObject.put("qq_client_id","101487368");
            account.setOauthResult(jsonObject.toJSONString());
            account.setAccessToken(jsonObject.toJSONString());
        }else if (account.getChannelCode().equals(channelCodeEnum.BAIDUTIEBA.getCode())){//百度贴吧 浏览器F12手动复制token
            String stoken = account.getStoken();
            String bduss = account.getBduss();
            if (StringUtils.isBlank(stoken)) {
                return Result.failed("stoken不能为空");
            }
            if (StringUtils.isBlank(bduss)) {
                return Result.failed("bduss不能为空");
            }

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("STOKEN",stoken.trim());
            jsonObject.put("BDUSS",bduss.trim());
            account.setOauthResult(jsonObject.toJSONString());
            account.setAccessToken(jsonObject.toJSONString());
        }else if (account.getChannelCode().equals(channelCodeEnum.WEIBO.getCode())){//微博
            if (isManualCallback(account.getAccountType())) {
                analyOauthResultData(account);
            }
            String access_token = account.getAccessToken();
//        String accountId = account.getAccountId();
            String uid = account.getTokenUid();
            // FIXME 判空没有打印出具体的参数名
            if (!isNotNull(access_token, uid)) {
                return Result.failed("缺少参数名称");
            }
        }
        return Result.succeed("检验成功");
    }

    /**
     * 对于手工的回调需要解析参数
     * @param account
     */
    public void analyOauthResultData(Account account) {
        String oauthResult = account.getOauthResult();
        if (StringUtils.isBlank(oauthResult)) {
            throw new ErrorCodeException("回填数据不能为空");
        }
        JSONObject jsonObject = JSONObject.parseObject(oauthResult);
        String token = jsonObject.getString("access_token");
        long expires_in = jsonObject.getLong("expires_in");
        String uid = jsonObject.getString("uid");
        account.setAccessToken(token);
        account.setExpiresIn(expires_in);
        account.setTokenUid(uid);
    }
//===========================================================
}
