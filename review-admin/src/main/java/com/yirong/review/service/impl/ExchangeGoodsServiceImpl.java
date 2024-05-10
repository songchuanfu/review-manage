package com.yirong.review.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.service.impl.BaseServiceImpl;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.dao.ExchangeGoodsDao;
import com.yirong.review.entity.ExchangeGoods;
import com.yirong.review.entity.ExchangeGoodsFile;
import com.yirong.review.service.IExchangeGoodsFileService;
import com.yirong.review.service.IExchangeGoodsService;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Service
public class ExchangeGoodsServiceImpl extends BaseServiceImpl<ExchangeGoodsDao, ExchangeGoods> implements IExchangeGoodsService {
    @Resource
    private ExchangeGoodsDao ExchangeGoodsDao;
    @Autowired
    private IExchangeGoodsFileService ExchangeGoodsFileService;

    public ExchangeGoodsServiceImpl() {
    }

    @Transactional
    public Result saveOrUpdateExchangeGoods(ExchangeGoods ExchangeGoods) {
        if (StringUtils.isBlank(ExchangeGoods.getId())) {
            this.saveExchangeGoods(ExchangeGoods);
        } else {
            this.upDateExchangeGoods(ExchangeGoods);
        }

        return Result.succeed("操作成功");
    }

    @Transactional
    @CspOperLog(description = "新增轮播图信息", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.ADD)
    public void saveExchangeGoods(ExchangeGoods ExchangeGoods) {
        this.ExchangeGoodsDao.insert(ExchangeGoods);

        if (ExchangeGoods.getRemoveFiles() != null && ExchangeGoods.getRemoveFiles().size() > 0) {
            List<String> remoFileArr = ExchangeGoods.getRemoveFiles();
            for (String removeFileId : remoFileArr) {
                ExchangeGoodsFileService.deleteFile(removeFileId);
            }
        }

        //保存文件关系
        if (ExchangeGoods.getExchangeGoodsFile() != null && ExchangeGoods.getExchangeGoodsFile().size() > 0) {
            for (int i = 0; i < ExchangeGoods.getExchangeGoodsFile().size(); i++) {
                ExchangeGoodsFile fileInfo = ExchangeGoods.getExchangeGoodsFile().get(i);
                if (null != fileInfo) {
                    fileInfo.setExchangeGoodsId(ExchangeGoods.getId());
                    fileInfo.setGroupType(ExchangeGoods.getUploadType().get(i));
                    ExchangeGoodsFileService.updateById(fileInfo);
                }
            }
        }
    }

    @Transactional
    @CspOperLog(description = "修改轮播图信息", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.EDITOR)
    public boolean upDateExchangeGoods(ExchangeGoods ExchangeGoods) {
        this.ExchangeGoodsDao.updateById(ExchangeGoods);

        if (ExchangeGoods.getRemoveFiles() != null && ExchangeGoods.getRemoveFiles().size() > 0) {
            List<String> remoFileArr = ExchangeGoods.getRemoveFiles();
            for (String removeFileId : remoFileArr) {
                ExchangeGoodsFileService.deleteFile(removeFileId);
            }
        }

        //保存文件关系
        if (ExchangeGoods.getExchangeGoodsFile() != null && ExchangeGoods.getExchangeGoodsFile().size() > 0) {
            for (int i = 0; i < ExchangeGoods.getExchangeGoodsFile().size(); i++) {
                ExchangeGoodsFile fileInfo = ExchangeGoods.getExchangeGoodsFile().get(i);
                if (null != fileInfo) {
                    fileInfo.setExchangeGoodsId(ExchangeGoods.getId());
                    fileInfo.setGroupType(ExchangeGoods.getUploadType().get(i));
                    ExchangeGoodsFileService.updateById(fileInfo);
                }
            }
        }
        return true;
    }

    public PageResult<ExchangeGoods> listData(Map<String, Object> params) {
        Integer curPage = MapUtils.getInteger(params, "page");
        Integer limit = MapUtils.getInteger(params, "limit");
        String orderField = MapUtils.getString(params, "orderField");
        String orderType = MapUtils.getString(params, "orderType");
        Page<ExchangeGoods> page = new Page(curPage == null ? 0L : (long) curPage, limit == null ? -1L : (long) limit);
        if (org.apache.commons.lang3.StringUtils.isNotBlank(orderField)) {
            page.addOrder("asc".equalsIgnoreCase(orderType) ? OrderItem.asc(StrUtil.toUnderlineCase(orderField)) : OrderItem.desc(StrUtil.toUnderlineCase(orderField)));
        }

        if (!"createTime".equalsIgnoreCase(orderField)) {
            page.addOrder(OrderItem.desc("create_time"));
        }

        List<ExchangeGoods> list = this.baseMapper.findList(page, params);
        list.forEach(ExchangeGoods -> {
            QueryWrapper<ExchangeGoodsFile> fileQueryWrapper = new QueryWrapper<>();
            fileQueryWrapper.eq("exchange_goods_id", ExchangeGoods.getId());
            List<ExchangeGoodsFile> fileList = ExchangeGoodsFileService.list(fileQueryWrapper);
            if (fileList != null && fileList.size() > 0) {
                ExchangeGoods.setExchangeGoodsFile(fileList);
            }
        });


        return PageResult.<ExchangeGoods>builder().data(list).code(0).count(page.getTotal()).build();
    }

}
