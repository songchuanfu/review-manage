package com.yirong.review.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.service.impl.BaseServiceImpl;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.common.utils.encrypt.SM2Util;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.dao.ChannelDao;
import com.yirong.review.entity.Channel;
import com.yirong.review.service.IChannelService;
import com.yirong.review.util.StringUtil;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;


@Service
public class ChannelServiceImpl extends BaseServiceImpl<ChannelDao, Channel> implements IChannelService {

    @Value("${csp.sm.sm2PrivateKey}")
    private String sm2PrivateKey;

    @Override
    public PageResult findChannelList(Map<String, Object> params, User user) throws Exception {
//        params.put("province",user.getProvince());
//        params.put("city",user.getCity());
//        params.put("unitId",user.getCompanyId());
        params.put("delStatus",'0');
//        params.put("createBy",user.getId());
        long curPage = MapUtils.getLong(params, "page");
        long limit = MapUtils.getLong(params, "limit");

        Page<Channel> page = new Page<>(curPage, limit);
        List<Channel> list = this.baseMapper.findChannelList(page, params);
        if (!list.isEmpty()){
            for (Channel channel : list){
                String configInfo = channel.getConfigInfo();
                if(StringUtil.isNotNullOrEmpty(configInfo)){
                    JSONObject configInfoJsonObject = JSONObject.parseObject(configInfo);
                    String clientId=configInfoJsonObject.getString("client_id");
                    String redirectUri=configInfoJsonObject.getString("redirect_uri");
                    String oauthUrl = "";
                    //如果是自动回调则拼接的参数不一样
//                Map<String,String> resultMap = new HashMap<>();
//                if(AccountCallbackTypeEnum.AUTOMATIC_CALLBACK.getCode() == channel.getAccountType()){
//                    String uid = UUID.randomUUID().toString().replaceAll("-","");
//                    oauthUrl = String.format(redirectUri,clientId,uid);
//                    resultMap.put("oauthLogId",uid);
//                }else{
                    oauthUrl = String.format(redirectUri, clientId);
//                }
//                resultMap.put("redirectUri",oauthUrl);
                    channel.setRedirectUri(oauthUrl);
                }
            }
        }


        return PageResult.<Channel>builder().data(list).code(0).count(page.getTotal()).build();
    }

    @Override
    public Result saveOrUpdateChannel(Channel channel, User user) throws Exception {
        if (StringUtils.isEmpty(channel.getId())) {
            // 判断账号名是否是唯一
            QueryWrapper<Channel> query = new QueryWrapper<Channel>();
            query.eq("del_status", "0");
            //一个渠道不能有相同的账号，但不同渠道可能存在相同的账号
            query.eq("channel_code", channel.getChannelCode());
            List<Channel> list = this.baseMapper.selectList(query);
            if(list != null && list.size() > 0){
                return Result.failed("账号已存在");
            }

            channel.setCreateBy(user.getId());
            channel.setCreateName(user.getFullName());
            channel.setCreateTime(new Date());
            channel.setDelStatus("0");
            this.baseMapper.insert(channel);
        } else {
            channel.setUpdateBy(user.getId());
            channel.setUpdateName(user.getFullName());
            channel.setUpdateTime(new Date());
            this.baseMapper.updateById(channel);
        }
        return Result.succeed(channel, "保存成功!");
    }

}
