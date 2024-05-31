package com.yirong.review.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.admin.dao.UserDao;
import com.yirong.csp.admin.dao.UserRoleDao;
import com.yirong.csp.admin.service.IParamService;
import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.service.impl.BaseServiceImpl;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.dao.BizUserInfoDao;
import com.yirong.review.entity.BizUserInfo;
import com.yirong.review.service.IBizUserInfoService;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Service
public class BizUserInfoServiceImpl extends BaseServiceImpl<BizUserInfoDao, BizUserInfo> implements IBizUserInfoService {
    @Resource
    private BizUserInfoDao BizUserInfoDao;
    @Resource
    private UserDao userDao;
    @Autowired
    private IParamService paramService;
    @Autowired
    private UserRoleDao userRoleDao;

    public BizUserInfoServiceImpl() {
    }

    @Transactional
    public Result saveOrUpdateBizUserInfo(BizUserInfo BizUserInfo) {
        if (StringUtils.isBlank(BizUserInfo.getId())) {
            this.saveBizUserInfo(BizUserInfo);
        } else {
            this.upDateBizUserInfo(BizUserInfo);
        }

        return Result.succeed("操作成功");
    }

    @Transactional
    @CspOperLog(description = "新增内容栏目信息",eventType = EventTypeEnum.SYS,operEvent = OperEventEnum.ADD)
    public void saveBizUserInfo(BizUserInfo BizUserInfo) {
        this.BizUserInfoDao.insert(BizUserInfo);
    }

    @Transactional
    @CspOperLog(description = "修改内容栏目信息",eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.EDITOR)
    public boolean upDateBizUserInfo(BizUserInfo BizUserInfo) {
        this.BizUserInfoDao.updateById(BizUserInfo);
        return true;
    }

    public PageResult<BizUserInfo> listData(Map<String, Object> params, User user) {
        Integer curPage = MapUtils.getInteger(params, "page");
        Integer limit = MapUtils.getInteger(params, "limit");
        String orderField = MapUtils.getString(params, "orderField");
        String orderType = MapUtils.getString(params, "orderType");
        Page<BizUserInfo> page = new Page(curPage == null ? 0L : (long)curPage, limit == null ? -1L : (long)limit);
        if (org.apache.commons.lang3.StringUtils.isNotBlank(orderField)) {
            page.addOrder(new OrderItem[]{"asc".equalsIgnoreCase(orderType) ? OrderItem.asc(StrUtil.toUnderlineCase(orderField)) : OrderItem.desc(StrUtil.toUnderlineCase(orderField))});
        }

        if (!"createTime".equalsIgnoreCase(orderField)) {
            page.addOrder(new OrderItem[]{OrderItem.desc("create_time")});
        }

        // 当前用户
        params.put("userId", user.getId());
        List<BizUserInfo> list = this.baseMapper.findList(page, params);
        return PageResult.<BizUserInfo>builder().data(list).code(0).count(page.getTotal()).build();
    }

}
