package com.yirong.review.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.annotation.LoginUser;
import com.yirong.csp.common.constant.CommonConstant;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.common.utils.VerifyUtil;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.csp.common.web.BaseController;
import com.yirong.review.entity.CarouselImage;
import com.yirong.review.entity.CarouselImageFile;
import com.yirong.review.service.ICarouselImageFileService;
import com.yirong.review.service.ICarouselImageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 轮播图管理
 *
 * @author songchuanfu
 * @date 2024年4月26日15:47:54
 **/

@RestController
@RequestMapping({"/carousel_image"})
@Api(tags = {"轮播图模块api"})
public class CarouselImageController extends BaseController {
    private static final Logger log = LoggerFactory.getLogger(CarouselImageController.class);
    @Autowired
    private ICarouselImageService carouselImageService;
    @Autowired
    private ICarouselImageFileService carouselImageFileService;

    public CarouselImageController() {
    }

    @ApiOperation("轮播图分页列表查询")
    @RequestMapping(value = {"/list"}, method = {RequestMethod.GET})
    @CspOperLog(description = "分页列表查询", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public PageResult<CarouselImage> queryPageList(@RequestParam Map<String, Object> params) {
        params.put("delFlag", CommonConstant.DEL_FLAG_0.toString());
        params.put("msgCategory", "1");
        return VerifyUtil.lenCheck(params.get("title"), 100) ? PageResult.failed("标题长度超过100字符！") : this.carouselImageService.listData(params);
    }

    @ApiOperation("新增或修改轮播图")
    @PostMapping({"/saveOrUpdate"})
    public Result saveOrUpdateCarouselImage(@RequestBody @Valid CarouselImage carouselImage, @LoginUser User user) {
        if (StringUtils.isBlank(carouselImage.getId())) {
            carouselImage.setCreateBy(user.getId());
            carouselImage.setCreateTime(new Date());
            this.carouselImageService.saveCarouselImage(carouselImage);
            return Result.succeed("操作成功");
        } else {
            carouselImage.setUpdateBy(user.getId());
            carouselImage.setUpdateTime(new Date());
            this.carouselImageService.upDateCarouselImage(carouselImage);
            return Result.succeed("操作成功");
        }
    }

    @ApiOperation("通过id删除轮播图")
    @RequestMapping(value = {"/delete"}, method = {RequestMethod.POST})
    @CspOperLog(description = "轮播图管理-通过id删除轮播图", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.DELETE)
    public Result<CarouselImage> delete(@RequestParam(name = "id", required = true) String id) {
        CarouselImage carouselImage = this.carouselImageService.getById(id);
        if (carouselImage == null) {
            return Result.failed("未找到对应实体");
        } else {
            boolean ok = this.carouselImageService.removeById(carouselImage);
            return ok ? Result.succeed("删除成功!") : Result.failed("删除失败!");
        }
    }

    @ApiOperation("通过id查询轮播图")
    @RequestMapping(value = {"/queryById"}, method = {RequestMethod.GET})
    @CspOperLog(description = "轮播图管理-通过id查询轮播图", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public Result<CarouselImage> queryById(@RequestParam(name = "id", required = true) String id) {
        CarouselImage carouselImage = this.carouselImageService.getById(id);

        QueryWrapper<CarouselImageFile> fileQueryWrapper = new QueryWrapper<>();
        fileQueryWrapper.eq("carousel_image_id",carouselImage.getId());
        List<CarouselImageFile> list = carouselImageFileService.list(fileQueryWrapper);
        if(list!=null&&list.size()>0){
            carouselImage.setCarouselImageFile(list);
        }
        return carouselImage == null ? Result.failed("未找到对应实体") : Result.succeed(carouselImage);
    }


}
