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
import com.yirong.review.dao.AnnocemRecordDao;
import com.yirong.review.entity.AnnocemRecord;
import com.yirong.review.service.IAnnocemRecordService;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Service
public class AnnocemRecordServiceImpl extends BaseServiceImpl<AnnocemRecordDao, AnnocemRecord> implements IAnnocemRecordService {
    @Resource
    private AnnocemRecordDao annocemRecordDao;
    @Resource
    private UserDao userDao;
    @Autowired
    private IParamService paramService;
    @Autowired
    private UserRoleDao userRoleDao;

    public AnnocemRecordServiceImpl() {
    }

    @Transactional
    public Result saveOrUpdateAnnocemRecord(AnnocemRecord annocemRecord) {
        if (StringUtils.isBlank(annocemRecord.getId())) {
            this.saveAnnocemRecord(annocemRecord);
        } else {
            this.upDateAnnocemRecord(annocemRecord);
        }

        return Result.succeed("操作成功");
    }

    @Transactional
    @CspOperLog(description = "新增信息",eventType = EventTypeEnum.SYS,operEvent = OperEventEnum.ADD)
    public void saveAnnocemRecord(AnnocemRecord annocemRecord) {
        this.annocemRecordDao.insert(annocemRecord);
    }

    @Transactional
    @CspOperLog(description = "修改信息",eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.EDITOR)
    public boolean upDateAnnocemRecord(AnnocemRecord annocemRecord) {
        this.annocemRecordDao.updateById(annocemRecord);
        return true;
    }

    public PageResult<AnnocemRecord> listData(Map<String, Object> params) {
        Integer curPage = MapUtils.getInteger(params, "page");
        Integer limit = MapUtils.getInteger(params, "limit");
        String orderField = MapUtils.getString(params, "orderField");
        String orderType = MapUtils.getString(params, "orderType");
        Page<AnnocemRecord> page = new Page(curPage == null ? 0L : (long)curPage, limit == null ? -1L : (long)limit);
        if (org.apache.commons.lang3.StringUtils.isNotBlank(orderField)) {
            page.addOrder(new OrderItem[]{"asc".equalsIgnoreCase(orderType) ? OrderItem.asc(StrUtil.toUnderlineCase(orderField)) : OrderItem.desc(StrUtil.toUnderlineCase(orderField))});
        }

        if (!"createTime".equalsIgnoreCase(orderField)) {
            page.addOrder(new OrderItem[]{OrderItem.desc("create_time")});
        }

        List<AnnocemRecord> list = this.baseMapper.findList(page, params);
        return PageResult.<AnnocemRecord>builder().data(list).code(0).count(page.getTotal()).build();
    }

}
