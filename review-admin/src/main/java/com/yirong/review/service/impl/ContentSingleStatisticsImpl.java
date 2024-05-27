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
import com.yirong.review.dao.ContentSingleStatisticsDao;
import com.yirong.review.entity.ContentSingleStatistics;
import com.yirong.review.entity.vo.ContentByOrgVO;
import com.yirong.review.entity.vo.ContentOrderVO;
import com.yirong.review.entity.vo.ContentTotal;
import com.yirong.review.service.IContentSingleStatisticsService;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Service
public class ContentSingleStatisticsImpl extends BaseServiceImpl<ContentSingleStatisticsDao, ContentSingleStatistics> implements IContentSingleStatisticsService {
    @Resource
    private ContentSingleStatisticsDao ContentSingleStatisticsDao;
    @Resource
    private UserDao userDao;
    @Autowired
    private IParamService paramService;
    @Autowired
    private UserRoleDao userRoleDao;

    public ContentSingleStatisticsImpl() {
    }

    @Transactional
    public Result saveOrUpdateContentSingleStatistics(ContentSingleStatistics ContentSingleStatistics) {
        if (StringUtils.isBlank(ContentSingleStatistics.getId())) {
            this.saveContentSingleStatistics(ContentSingleStatistics);
        } else {
            this.upDateContentSingleStatistics(ContentSingleStatistics);
        }

        return Result.succeed("操作成功");
    }

    @Transactional
    @CspOperLog(description = "新增文章统计信息",eventType = EventTypeEnum.SYS,operEvent = OperEventEnum.ADD)
    public void saveContentSingleStatistics(ContentSingleStatistics ContentSingleStatistics) {
        this.ContentSingleStatisticsDao.insert(ContentSingleStatistics);
    }

    @Transactional
    @CspOperLog(description = "修改文章统计信息",eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.EDITOR)
    public boolean upDateContentSingleStatistics(ContentSingleStatistics ContentSingleStatistics) {
        this.ContentSingleStatisticsDao.updateById(ContentSingleStatistics);
        return true;
    }

    public PageResult<ContentSingleStatistics> listData(Map<String, Object> params) {
        Integer curPage = MapUtils.getInteger(params, "page");
        Integer limit = MapUtils.getInteger(params, "limit");
        String orderField = MapUtils.getString(params, "orderField");
        String orderType = MapUtils.getString(params, "orderType");
        Page<ContentSingleStatistics> page = new Page(curPage == null ? 0L : (long)curPage, limit == null ? -1L : (long)limit);
        if (org.apache.commons.lang3.StringUtils.isNotBlank(orderField)) {
            page.addOrder(new OrderItem[]{"asc".equalsIgnoreCase(orderType) ? OrderItem.asc(StrUtil.toUnderlineCase(orderField)) : OrderItem.desc(StrUtil.toUnderlineCase(orderField))});
        }

        if (!"createTime".equalsIgnoreCase(orderField)) {
            page.addOrder(new OrderItem[]{OrderItem.desc("create_time")});
        }

        List<ContentSingleStatistics> list = this.baseMapper.findList(page, params);
        return PageResult.<ContentSingleStatistics>builder().data(list).code(0).count(page.getTotal()).build();
    }

    @Override
    public PageResult<ContentByOrgVO> queryContentByOrgList(Map<String, Object> params) {
        Integer curPage = MapUtils.getInteger(params, "page");
        Integer limit = MapUtils.getInteger(params, "limit");
        Page<ContentSingleStatistics> page = new Page(curPage == null ? 0L : (long)curPage, limit == null ? -1L : (long)limit);
        List<ContentByOrgVO> list = this.baseMapper.queryContentByOrgList(page, params);
        return PageResult.<ContentByOrgVO>builder().data(list).code(0).count(page.getTotal()).build();
    }

    @Override
    public PageResult<ContentOrderVO> queryContentOrderList(Map<String, Object> params) {
        Integer curPage = MapUtils.getInteger(params, "page");
        Integer limit = MapUtils.getInteger(params, "limit");
        Page<ContentSingleStatistics> page = new Page(curPage == null ? 0L : (long)curPage, limit == null ? -1L : (long)limit);
        List<ContentOrderVO> list = this.baseMapper.queryContentOrderList(page, params);
        return PageResult.<ContentOrderVO>builder().data(list).code(0).count(page.getTotal()).build();
    }

    @Override
    public ContentTotal queryContentTotal() {
        return this.baseMapper.queryContentTotal();
    }

}
