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
import com.yirong.review.dao.CarouselImageDao;
import com.yirong.review.entity.CarouselImage;
import com.yirong.review.entity.CarouselImageFile;
import com.yirong.review.service.ICarouselImageFileService;
import com.yirong.review.service.ICarouselImageService;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Service
public class CarouselImageServiceImpl extends BaseServiceImpl<CarouselImageDao, CarouselImage> implements ICarouselImageService {
    @Resource
    private CarouselImageDao carouselImageDao;
    @Autowired
    private ICarouselImageFileService carouselImageFileService;

    public CarouselImageServiceImpl() {
    }

    @Transactional
    public Result saveOrUpdateCarouselImage(CarouselImage CarouselImage) {
        if (StringUtils.isBlank(CarouselImage.getId())) {
            this.saveCarouselImage(CarouselImage);
        } else {
            this.upDateCarouselImage(CarouselImage);
        }

        return Result.succeed("操作成功");
    }

    @Transactional
    @CspOperLog(description = "新增轮播图信息", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.ADD)
    public void saveCarouselImage(CarouselImage carouselImage) {
        this.carouselImageDao.insert(carouselImage);

        if (carouselImage.getRemoveFiles() != null && carouselImage.getRemoveFiles().size() > 0) {
            List<String> remoFileArr = carouselImage.getRemoveFiles();
            for (String removeFileId : remoFileArr) {
                carouselImageFileService.deleteFile(removeFileId);
            }
        }

        //保存文件关系
        if (carouselImage.getCarouselImageFile() != null && carouselImage.getCarouselImageFile().size() > 0) {
            for (int i = 0; i < carouselImage.getCarouselImageFile().size(); i++) {
                CarouselImageFile fileInfo = carouselImage.getCarouselImageFile().get(i);
                if (null != fileInfo) {
                    fileInfo.setCarouselImageId(carouselImage.getId());
                    fileInfo.setGroupType(carouselImage.getUploadType().get(i));
                    carouselImageFileService.updateById(fileInfo);
                }
            }
        }
    }

    @Transactional
    @CspOperLog(description = "修改轮播图信息", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.EDITOR)
    public boolean upDateCarouselImage(CarouselImage carouselImage) {
        this.carouselImageDao.updateById(carouselImage);

        if (carouselImage.getRemoveFiles() != null && carouselImage.getRemoveFiles().size() > 0) {
            List<String> remoFileArr = carouselImage.getRemoveFiles();
            for (String removeFileId : remoFileArr) {
                carouselImageFileService.deleteFile(removeFileId);
            }
        }

        //保存文件关系
        if (carouselImage.getCarouselImageFile() != null && carouselImage.getCarouselImageFile().size() > 0) {
            for (int i = 0; i < carouselImage.getCarouselImageFile().size(); i++) {
                CarouselImageFile fileInfo = carouselImage.getCarouselImageFile().get(i);
                if (null != fileInfo) {
                    fileInfo.setCarouselImageId(carouselImage.getId());
                    fileInfo.setGroupType(carouselImage.getUploadType().get(i));
                    carouselImageFileService.updateById(fileInfo);
                }
            }
        }
        return true;
    }

    public PageResult<CarouselImage> listData(Map<String, Object> params) {
        Integer curPage = MapUtils.getInteger(params, "page");
        Integer limit = MapUtils.getInteger(params, "limit");
        String orderField = MapUtils.getString(params, "orderField");
        String orderType = MapUtils.getString(params, "orderType");
        Page<CarouselImage> page = new Page(curPage == null ? 0L : (long) curPage, limit == null ? -1L : (long) limit);
        if (org.apache.commons.lang3.StringUtils.isNotBlank(orderField)) {
            page.addOrder("asc".equalsIgnoreCase(orderType) ? OrderItem.asc(StrUtil.toUnderlineCase(orderField)) : OrderItem.desc(StrUtil.toUnderlineCase(orderField)));
        }

        if (!"createTime".equalsIgnoreCase(orderField)) {
            page.addOrder(OrderItem.desc("create_time"));
        }

        List<CarouselImage> list = this.baseMapper.findList(page, params);
        list.forEach(carouselImage -> {
            QueryWrapper<CarouselImageFile> fileQueryWrapper = new QueryWrapper<>();
            fileQueryWrapper.eq("carousel_image_id", carouselImage.getId());
            List<CarouselImageFile> fileList = carouselImageFileService.list(fileQueryWrapper);
            if (fileList != null && fileList.size() > 0) {
                carouselImage.setCarouselImageFile(fileList);
            }
        });


        return PageResult.<CarouselImage>builder().data(list).code(0).count(page.getTotal()).build();
    }

}
