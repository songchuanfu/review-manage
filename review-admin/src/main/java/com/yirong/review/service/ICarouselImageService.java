package com.yirong.review.service;

import com.yirong.csp.common.service.IBaseService;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.CarouselImage;

import java.util.Map;

/**
 * 敏感词接口
 *
 * @author songchuanfu
 * @date 2024/04/19 16:37
 **/
public interface ICarouselImageService extends IBaseService<CarouselImage> {
    void saveCarouselImage(CarouselImage CarouselImage);

    Result saveOrUpdateCarouselImage(CarouselImage CarouselImage);

    boolean upDateCarouselImage(CarouselImage CarouselImage);

    PageResult<CarouselImage> listData(Map<String, Object> params);


}
