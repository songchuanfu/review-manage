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
import com.yirong.review.dao.BizContentDao;
import com.yirong.review.entity.BizContent;
import com.yirong.review.entity.BizContentFile;
import com.yirong.review.entity.ContentSingleStatistics;
import com.yirong.review.service.IBizContentFileService;
import com.yirong.review.service.IBizContentService;
import com.yirong.review.service.IContentSingleStatisticsService;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class BizContentServiceImpl extends BaseServiceImpl<BizContentDao, BizContent> implements IBizContentService {
    @Resource
    private BizContentDao BizContentDao;
    @Autowired
    private IBizContentFileService BizContentFileService;
    @Autowired
    private IContentSingleStatisticsService ContentSingleStatisticsService;

    public BizContentServiceImpl() {
    }

    @Transactional
    public Result saveOrUpdateBizContent(BizContent BizContent) {
        if (StringUtils.isBlank(BizContent.getId())) {
            this.saveBizContent(BizContent);
        } else {
            this.upDateBizContent(BizContent);
        }

        return Result.succeed("操作成功");
    }

    @Transactional
    @CspOperLog(description = "新增文章管理信息", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.ADD)
    public void saveBizContent(BizContent BizContent) {
        this.BizContentDao.insert(BizContent);

        if (BizContent.getRemoveFiles() != null && BizContent.getRemoveFiles().size() > 0) {
            List<String> remoFileArr = BizContent.getRemoveFiles();
            for (String removeFileId : remoFileArr) {
                BizContentFileService.deleteFile(removeFileId);
            }
        }

        //保存文件关系
        if (BizContent.getBizContentFile() != null && BizContent.getBizContentFile().size() > 0) {
            for (int i = 0; i < BizContent.getBizContentFile().size(); i++) {
                BizContentFile fileInfo = BizContent.getBizContentFile().get(i);
                if (null != fileInfo) {
                    fileInfo.setBizContentId(BizContent.getId());
                    fileInfo.setGroupType(BizContent.getUploadType().get(i));
                    BizContentFileService.updateById(fileInfo);
                }
            }
        }
    }

    @Transactional
    @CspOperLog(description = "修改文章管理信息", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.EDITOR)
    public boolean upDateBizContent(BizContent BizContent) {
        this.BizContentDao.updateById(BizContent);

        if (BizContent.getRemoveFiles() != null && BizContent.getRemoveFiles().size() > 0) {
            List<String> remoFileArr = BizContent.getRemoveFiles();
            for (String removeFileId : remoFileArr) {
                BizContentFileService.deleteFile(removeFileId);
            }
        }

        //保存文件关系
        if (BizContent.getBizContentFile() != null && BizContent.getBizContentFile().size() > 0) {
            for (int i = 0; i < BizContent.getBizContentFile().size(); i++) {
                BizContentFile fileInfo = BizContent.getBizContentFile().get(i);
                if (null != fileInfo) {
                    fileInfo.setBizContentId(BizContent.getId());
                    fileInfo.setGroupType(BizContent.getUploadType().get(i));
                    BizContentFileService.updateById(fileInfo);
                }
            }
        }
        return true;
    }

    public PageResult<BizContent> listData(Map<String, Object> params) {
        Integer curPage = MapUtils.getInteger(params, "page");
        Integer limit = MapUtils.getInteger(params, "limit");
        String orderField = MapUtils.getString(params, "orderField");
        String orderType = MapUtils.getString(params, "orderType");
        Page<BizContent> page = new Page(curPage == null ? 0L : (long) curPage, limit == null ? -1L : (long) limit);
        if (org.apache.commons.lang3.StringUtils.isNotBlank(orderField)) {
            page.addOrder("asc".equalsIgnoreCase(orderType) ? OrderItem.asc(StrUtil.toUnderlineCase(orderField)) : OrderItem.desc(StrUtil.toUnderlineCase(orderField)));
        }

        if (!"createTime".equalsIgnoreCase(orderField)) {
            page.addOrder(OrderItem.desc("create_time"));
        }

        List<BizContent> list = this.baseMapper.findList(page, params);
        list.forEach(content -> {
            QueryWrapper<BizContentFile> fileQueryWrapper = new QueryWrapper<>();
            fileQueryWrapper.eq("biz_content_id", content.getId());
            List<BizContentFile> fileList = BizContentFileService.list(fileQueryWrapper);
            if (fileList != null && fileList.size() > 0) {
                content.setBizContentFile(fileList);
            }
        });

        // 访问一次详情，累计加一次浏览量
        String id = MapUtils.getString(params, "id");
        if(id != null) {
            params.put("contentId", id);
            params.put("id", "");
            PageResult<ContentSingleStatistics> contentResult = ContentSingleStatisticsService.listData(params);
            if(contentResult != null && contentResult.getData().size() > 0) {
                List<ContentSingleStatistics> data = contentResult.getData();
                // 如果该用户已经浏览过，则浏览量+1
                if(data != null && data.size() > 0) {
                    // 取出一条记录 用户id和文章id唯一
                    ContentSingleStatistics contentNew = data.get(0);
                    contentNew.setViews(1 + contentNew.getViews());
                    this.ContentSingleStatisticsService.upDateContentSingleStatistics(contentNew);
                }
            }else {
                // 用户第一次浏览该文章
                ContentSingleStatistics contentSingleStatistics = new ContentSingleStatistics();
                contentSingleStatistics.setUserId((String)params.get("userId"));
                contentSingleStatistics.setContentId(id);
                contentSingleStatistics.setPublishTime(new Date());
                contentSingleStatistics.setCreateTime(new Date());
                this.ContentSingleStatisticsService.saveContentSingleStatistics(contentSingleStatistics);
            }
        }

        return PageResult.<BizContent>builder().data(list).code(0).count(page.getTotal()).build();
    }

    @Override
    public boolean contentLikes(BizContent content) {
        ContentSingleStatistics contentss = ContentSingleStatisticsService.getById(content.getId());
        if(contentss != null) {
            // 更新点赞次数
            contentss.setLikes(1 + contentss.getLikes());
            this.ContentSingleStatisticsService.upDateContentSingleStatistics(contentss);
        }
        return false;
    }

    @Override
    public boolean contentShares(BizContent content) {
        ContentSingleStatistics contentss = ContentSingleStatisticsService.getById(content.getId());
        if(contentss != null) {
            // 更新点赞次数
            contentss.setShares(1 + contentss.getLikes());
            this.ContentSingleStatisticsService.upDateContentSingleStatistics(contentss);
        }
        return false;
    }

}
