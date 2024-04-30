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
import com.yirong.review.dao.UserAuthDao;
import com.yirong.review.entity.UserAuth;
import com.yirong.review.service.IUserAuthService;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Service
public class UserAuthServiceImpl extends BaseServiceImpl<UserAuthDao, UserAuth> implements IUserAuthService {
    @Resource
    private UserAuthDao userAuthDao;
    @Resource
    private UserDao userDao;
    @Autowired
    private IParamService paramService;
    @Autowired
    private UserRoleDao userRoleDao;

    public UserAuthServiceImpl() {
    }

    @Transactional
    public Result saveOrUpdateUserAuth(UserAuth userAuth) {
        if (StringUtils.isBlank(userAuth.getId())) {
            this.saveUserAuth(userAuth);
        } else {
            this.upDateUserAuth(userAuth);
        }

        return Result.succeed("操作成功");
    }

    @Transactional
    @CspOperLog(description = "新增用户认证信息",eventType = EventTypeEnum.SYS,operEvent = OperEventEnum.ADD)
    public void saveUserAuth(UserAuth userAuth) {
        this.userAuthDao.insert(userAuth);
    }

    @Transactional
    @CspOperLog(description = "修改用户认证信息",eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.EDITOR)
    public boolean upDateUserAuth(UserAuth userAuth) {
        this.userAuthDao.updateById(userAuth);
        return true;
    }

    public PageResult<UserAuth> listData(Map<String, Object> params) {
        Integer curPage = MapUtils.getInteger(params, "page");
        Integer limit = MapUtils.getInteger(params, "limit");
        String orderField = MapUtils.getString(params, "orderField");
        String orderType = MapUtils.getString(params, "orderType");
        Page<UserAuth> page = new Page(curPage == null ? 0L : (long)curPage, limit == null ? -1L : (long)limit);
        if (org.apache.commons.lang3.StringUtils.isNotBlank(orderField)) {
            page.addOrder(new OrderItem[]{"asc".equalsIgnoreCase(orderType) ? OrderItem.asc(StrUtil.toUnderlineCase(orderField)) : OrderItem.desc(StrUtil.toUnderlineCase(orderField))});
        }

        if (!"createTime".equalsIgnoreCase(orderField)) {
            page.addOrder(new OrderItem[]{OrderItem.desc("create_time")});
        }

        List<UserAuth> list = this.baseMapper.findList(page, params);
        return PageResult.<UserAuth>builder().data(list).code(0).count(page.getTotal()).build();
    }

}
