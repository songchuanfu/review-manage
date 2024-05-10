package com.yirong.review.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.admin.dao.UserDao;
import com.yirong.csp.admin.dao.UserRoleDao;
import com.yirong.csp.admin.service.IParamService;
import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.service.impl.BaseServiceImpl;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.dao.UserCodeExchangeDao;
import com.yirong.review.entity.UserCodeExchange;
import com.yirong.review.service.IUserCodeExchangeService;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Service
public class UserCodeExchangeServiceImpl extends BaseServiceImpl<UserCodeExchangeDao, UserCodeExchange> implements IUserCodeExchangeService {
    @Resource
    private UserCodeExchangeDao UserCodeExchangeDao;
    @Resource
    private UserDao userDao;
    @Autowired
    private IParamService paramService;
    @Autowired
    private UserRoleDao userRoleDao;

    public UserCodeExchangeServiceImpl() {
    }

    @Transactional
    public Result saveOrUpdateUserCodeExchange(UserCodeExchange UserCodeExchange) {
        if (StringUtils.isBlank(UserCodeExchange.getId())) {
            this.saveUserCodeExchange(UserCodeExchange);
        } else {
            this.upDateUserCodeExchange(UserCodeExchange);
        }

        return Result.succeed("操作成功");
    }

    @Transactional
    @CspOperLog(description = "新增KOL信息信息",eventType = EventTypeEnum.SYS,operEvent = OperEventEnum.ADD)
    public void saveUserCodeExchange(UserCodeExchange UserCodeExchange) {
        this.UserCodeExchangeDao.insert(UserCodeExchange);
    }

    @Transactional
    @CspOperLog(description = "修改KOL信息信息",eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.EDITOR)
    public boolean upDateUserCodeExchange(UserCodeExchange UserCodeExchange) {
        this.UserCodeExchangeDao.updateById(UserCodeExchange);
        return true;
    }

    public PageResult<UserCodeExchange> listData(Map<String, Object> params) {
        Integer curPage = MapUtils.getInteger(params, "page");
        Integer limit = MapUtils.getInteger(params, "limit");
        String orderField = MapUtils.getString(params, "orderField");
        String orderType = MapUtils.getString(params, "orderType");
        Page<UserCodeExchange> page = new Page(curPage == null ? 0L : (long)curPage, limit == null ? -1L : (long)limit);
        if (org.apache.commons.lang3.StringUtils.isNotBlank(orderField)) {
            page.addOrder(new OrderItem[]{"asc".equalsIgnoreCase(orderType) ? OrderItem.asc(StrUtil.toUnderlineCase(orderField)) : OrderItem.desc(StrUtil.toUnderlineCase(orderField))});
        }

        if (!"createTime".equalsIgnoreCase(orderField)) {
            page.addOrder(new OrderItem[]{OrderItem.desc("create_time")});
        }

        List<UserCodeExchange> list = this.baseMapper.findList(page, params);
        return PageResult.<UserCodeExchange>builder().data(list).code(0).count(page.getTotal()).build();
    }

}
