package com.yirong.review.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.admin.dao.UserDao;
import com.yirong.csp.admin.dao.UserRoleDao;
import com.yirong.csp.admin.service.IParamService;
import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.service.impl.BaseServiceImpl;
import com.yirong.csp.common.utils.DateUtils;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.dao.UserPointsDao;
import com.yirong.review.entity.UserPoints;
import com.yirong.review.service.IUserPointsService;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class UserPointsServiceImpl extends BaseServiceImpl<UserPointsDao, UserPoints> implements IUserPointsService {
    @Resource
    private UserPointsDao UserPointsDao;
    @Resource
    private UserDao userDao;
    @Autowired
    private IParamService paramService;
    @Autowired
    private UserRoleDao userRoleDao;

    public UserPointsServiceImpl() {
    }

    @Transactional
    public Result saveOrUpdateUserPoints(UserPoints UserPoints) {
        if (StringUtils.isBlank(UserPoints.getId())) {
            // 三个月后过期时间
            if(UserPoints.getJfNum() > 0) {
                UserPoints.setExpireTime(DateUtils.addMonths(new Date(), 3));
            }
            this.saveUserPoints(UserPoints);
        } else {
            this.upDateUserPoints(UserPoints);
        }

        return Result.succeed("操作成功");
    }

    @Transactional
    @CspOperLog(description = "新增信息",eventType = EventTypeEnum.SYS,operEvent = OperEventEnum.ADD)
    public void saveUserPoints(UserPoints UserPoints) {
        // 三个月后过期时间
        if(UserPoints.getJfNum() > 0) {
            UserPoints.setExpireTime(DateUtils.addMonths(new Date(), 3));
        }
        this.UserPointsDao.insert(UserPoints);
    }

    @Override
    public void deleteByTaskId(String taskId, String userId) {
        UserPoints UserPoints = this.getOne(new QueryWrapper<UserPoints>().eq("task_id", taskId).eq("user_id", userId));
        if (UserPoints != null) {
            this.removeById(UserPoints.getId());
        }
    }

    @Transactional
    @CspOperLog(description = "修改信息",eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.EDITOR)
    public boolean upDateUserPoints(UserPoints UserPoints) {
        this.UserPointsDao.updateById(UserPoints);
        return true;
    }

    public PageResult<UserPoints> listData(Map<String, Object> params) {
        Integer curPage = MapUtils.getInteger(params, "page");
        Integer limit = MapUtils.getInteger(params, "limit");
        String orderField = MapUtils.getString(params, "orderField");
        String orderType = MapUtils.getString(params, "orderType");
        Page<UserPoints> page = new Page(curPage == null ? 0L : (long)curPage, limit == null ? -1L : (long)limit);
        if (org.apache.commons.lang3.StringUtils.isNotBlank(orderField)) {
            page.addOrder(new OrderItem[]{"asc".equalsIgnoreCase(orderType) ? OrderItem.asc(StrUtil.toUnderlineCase(orderField)) : OrderItem.desc(StrUtil.toUnderlineCase(orderField))});
        }

        if (!"createTime".equalsIgnoreCase(orderField)) {
            page.addOrder(new OrderItem[]{OrderItem.desc("create_time")});
        }

        List<UserPoints> list = this.baseMapper.findList(page, params);
        return PageResult.<UserPoints>builder().data(list).code(0).count(page.getTotal()).build();
    }

    @Override
    public Integer queryUserScore(String userId) {
        return this.baseMapper.queryUserScore(userId);
    }

    @Override
    public List<UserPoints> listPointsExpiration() {
        return this.baseMapper.listPointsExpiration();
    }

    @Override
    public PageResult<UserPoints> pointsOrderList(Map<String, Object> params) {
        Integer curPage = MapUtils.getInteger(params, "page");
        Integer limit = MapUtils.getInteger(params, "limit");
        String orderField = MapUtils.getString(params, "orderField");
        String orderType = MapUtils.getString(params, "orderType");
        Page<UserPoints> page = new Page(curPage == null ? 0L : (long)curPage, limit == null ? -1L : (long)limit);
        if (org.apache.commons.lang3.StringUtils.isNotBlank(orderField)) {
            page.addOrder(new OrderItem[]{"asc".equalsIgnoreCase(orderType) ? OrderItem.asc(StrUtil.toUnderlineCase(orderField)) : OrderItem.desc(StrUtil.toUnderlineCase(orderField))});
        }

        /*if (!"createTime".equalsIgnoreCase(orderField)) {
            page.addOrder(new OrderItem[]{OrderItem.desc("create_time")});
        }*/

        List<UserPoints> list = this.baseMapper.pointsOrderList(page, params);
        return PageResult.<UserPoints>builder().data(list).code(0).count(page.getTotal()).build();
    }

    @Override
    public UserPoints myPointTotal(Map<String, Object> params) {
        return this.baseMapper.pointsOrderList(null, params).get(0);
    }

    @Override
    public List<UserPoints> queryUserScoreList(String id) {
        return this.baseMapper.queryUserScoreList(id);

    }


}
