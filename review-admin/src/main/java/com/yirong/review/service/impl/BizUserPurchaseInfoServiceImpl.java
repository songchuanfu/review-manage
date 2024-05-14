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
import com.yirong.review.dao.BizUserPurchaseInfoDao;
import com.yirong.review.entity.BizUserPurchaseInfo;
import com.yirong.review.service.IBizUserPurchaseInfoService;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Service
public class BizUserPurchaseInfoServiceImpl extends BaseServiceImpl<BizUserPurchaseInfoDao, BizUserPurchaseInfo> implements IBizUserPurchaseInfoService {
    @Resource
    private BizUserPurchaseInfoDao BizUserPurchaseInfoDao;
    @Resource
    private UserDao userDao;
    @Autowired
    private IParamService paramService;
    @Autowired
    private UserRoleDao userRoleDao;

    public BizUserPurchaseInfoServiceImpl() {
    }

    @Transactional
    public Result saveOrUpdateBizUserPurchaseInfo(BizUserPurchaseInfo BizUserPurchaseInfo) {
        if (StringUtils.isBlank(BizUserPurchaseInfo.getId())) {
            this.saveBizUserPurchaseInfo(BizUserPurchaseInfo);
        } else {
            this.upDateBizUserPurchaseInfo(BizUserPurchaseInfo);
        }

        return Result.succeed("操作成功");
    }

    @Transactional
    @CspOperLog(description = "新增内容栏目信息",eventType = EventTypeEnum.SYS,operEvent = OperEventEnum.ADD)
    public void saveBizUserPurchaseInfo(BizUserPurchaseInfo BizUserPurchaseInfo) {
        this.BizUserPurchaseInfoDao.insert(BizUserPurchaseInfo);
    }

    @Transactional
    @CspOperLog(description = "修改内容栏目信息",eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.EDITOR)
    public boolean upDateBizUserPurchaseInfo(BizUserPurchaseInfo BizUserPurchaseInfo) {
        this.BizUserPurchaseInfoDao.updateById(BizUserPurchaseInfo);
        return true;
    }

    public PageResult<BizUserPurchaseInfo> listData(Map<String, Object> params) {
        Integer curPage = MapUtils.getInteger(params, "page");
        Integer limit = MapUtils.getInteger(params, "limit");
        String orderField = MapUtils.getString(params, "orderField");
        String orderType = MapUtils.getString(params, "orderType");
        Page<BizUserPurchaseInfo> page = new Page(curPage == null ? 0L : (long)curPage, limit == null ? -1L : (long)limit);
        if (org.apache.commons.lang3.StringUtils.isNotBlank(orderField)) {
            page.addOrder(new OrderItem[]{"asc".equalsIgnoreCase(orderType) ? OrderItem.asc(StrUtil.toUnderlineCase(orderField)) : OrderItem.desc(StrUtil.toUnderlineCase(orderField))});
        }

        if (!"createTime".equalsIgnoreCase(orderField)) {
            page.addOrder(new OrderItem[]{OrderItem.desc("create_time")});
        }

        List<BizUserPurchaseInfo> list = this.baseMapper.findList(page, params);
        return PageResult.<BizUserPurchaseInfo>builder().data(list).code(0).count(page.getTotal()).build();
    }

}
