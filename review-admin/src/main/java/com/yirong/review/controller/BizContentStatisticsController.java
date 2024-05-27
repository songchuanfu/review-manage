package com.yirong.review.controller;

import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.annotation.LoginUser;
import com.yirong.csp.common.constant.CommonConstant;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.utils.VerifyUtil;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.csp.common.web.BaseController;
import com.yirong.review.entity.BizContent;
import com.yirong.review.entity.ContentSingleStatistics;
import com.yirong.review.entity.vo.ContentByOrgVO;
import com.yirong.review.entity.vo.ContentOrderVO;
import com.yirong.review.entity.vo.ContentTotal;
import com.yirong.review.service.IBizContentService;
import com.yirong.review.service.IContentSingleStatisticsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 单篇文章统计
 *
 * @author songchuanfu
 * @date 2024年4月26日15:47:54
 **/

@RestController
@RequestMapping({"/content_single_statistics"})
@Api(tags = {"文章统计模块api"})
public class BizContentStatisticsController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(BizContentStatisticsController.class);
    @Autowired
    private IContentSingleStatisticsService ContentSingleStatisticsService;
    @Autowired
    private IBizContentService bizContentService;

    public BizContentStatisticsController() {
    }

    @ApiOperation("文章统计分页列表查询")
    @RequestMapping(value = {"/list"}, method = {RequestMethod.GET})
    @CspOperLog(description = "分页列表查询", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public PageResult<ContentSingleStatistics> queryPageList(@RequestParam Map<String, Object> params) {
        params.put("delFlag", CommonConstant.DEL_FLAG_0.toString());
        params.put("msgCategory", "1");
        return VerifyUtil.lenCheck(params.get("contentTitle"), 100) ? PageResult.failed("标题长度超过100字符！") : this.ContentSingleStatisticsService.listData(params);
    }

    /*@ApiOperation("新增或修改文章统计")
    @PostMapping({"/saveOrUpdate"})
    public Result saveOrUpdateContentSingleStatistics(@RequestBody @Valid ContentSingleStatistics ContentSingleStatistics, @LoginUser User user) {
        // 校验文章id是否存在
        String contentId = ContentSingleStatistics.getContentId();
        String userId = user.getId();
        BizContent content = bizContentService.getById(contentId);
        if(content == null) {
            return Result.failed("文章不存在！");
        }
        // 根据用户查询和文章id查询是否存在记录
        Map<String, Object> params = new HashMap<>();
        params.put("contentId", contentId);
        params.put("userId", userId);
        PageResult<ContentSingleStatistics> contentResult = ContentSingleStatisticsService.listData(params);
        if(contentResult == null) {
            ContentSingleStatistics.setCreateBy(user.getId());
            ContentSingleStatistics.setCreateTime(new java.util.Date());
            this.ContentSingleStatisticsService.saveContentSingleStatistics(ContentSingleStatistics);
            return Result.succeed("操作成功");
        }else {
            ContentSingleStatistics.setUpdateBy(user.getId());
            ContentSingleStatistics.setUpdateTime(new java.util.Date());
            this.ContentSingleStatisticsService.upDateContentSingleStatistics(ContentSingleStatistics);
            return Result.succeed("操作成功");
        }
    }*/

    /*@ApiOperation("通过id删除文章统计")
    @RequestMapping(value = {"/delete"}, method = {RequestMethod.POST})
    @CspOperLog(description = "文章统计-通过id删除文章统计", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.DELETE)
    public Result<ContentSingleStatistics> delete(@RequestParam(name = "id", required = true) String id) {
        ContentSingleStatistics ContentSingleStatistics = this.ContentSingleStatisticsService.getById(id);
        if (ContentSingleStatistics == null) {
            return Result.failed("未找到对应实体");
        } else {
            boolean ok = this.ContentSingleStatisticsService.removeById(ContentSingleStatistics);
            return ok ? Result.succeed("删除成功!") : Result.failed("删除失败!");
        }
    }*/

    @ApiOperation("通过id查询文章统计")
    @RequestMapping(value = {"/queryById"}, method = {RequestMethod.GET})
    @CspOperLog(description = "文章统计-通过id查询文章统计", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public Result<ContentSingleStatistics> queryById(@RequestParam(name = "id", required = true) String id) {
        ContentSingleStatistics ContentSingleStatistics = this.ContentSingleStatisticsService.getById(id);
        return ContentSingleStatistics == null ? Result.failed("未找到对应实体") : Result.succeed(ContentSingleStatistics);
    }

    @ApiOperation("文章统计发布数量分页列表-按组织排名")
    @RequestMapping(value = {"/queryContentByOrgList"}, method = {RequestMethod.GET})
    @CspOperLog(description = "文章统计分页列表发布数量", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public PageResult<ContentByOrgVO> queryContentByOrgList(@RequestParam Map<String, Object> params) {
        return this.ContentSingleStatisticsService.queryContentByOrgList(params);
    }

    @ApiOperation("文章统计总排名分页列表排名")
    @RequestMapping(value = {"/queryContentOrderList"}, method = {RequestMethod.GET})
    @CspOperLog(description = "文章统计分页列表", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public PageResult<ContentOrderVO> queryContentByCityList(@RequestParam Map<String, Object> params) {
        return this.ContentSingleStatisticsService.queryContentOrderList(params);
    }

    @ApiOperation("文章统计总量")
    @RequestMapping(value = {"/queryContentTotal"}, method = {RequestMethod.GET})
    @CspOperLog(description = "文章统计总量", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public ContentTotal queryContentTotal() {
        return this.ContentSingleStatisticsService.queryContentTotal();
    }


}
