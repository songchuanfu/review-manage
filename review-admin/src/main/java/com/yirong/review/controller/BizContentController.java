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
import com.yirong.review.entity.BizContent;
import com.yirong.review.entity.BizContentFile;
import com.yirong.review.service.IBizContentFileService;
import com.yirong.review.service.IBizContentService;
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
 * 文章管理
 *
 * @author songchuanfu
 * @date 2024年4月26日15:47:54
 **/

@RestController
@RequestMapping({"/biz_content"})
@Api(tags = {"文章管理api"})
public class BizContentController extends BaseController {
	private static final Logger log = LoggerFactory.getLogger(BizContentController.class);
	@Autowired
	private IBizContentService bizContentService;
	@Autowired
	private IBizContentFileService BizContentFileService;

	public BizContentController() {
	}

	@ApiOperation("文章管理分页列表查询")
	@RequestMapping(value = {"/list"}, method = {RequestMethod.GET})
	@CspOperLog(description = "分页列表查询", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
	public PageResult<BizContent> queryPageList(@RequestParam Map<String, Object> params, @LoginUser User user) {
		params.put("delFlag", CommonConstant.DEL_FLAG_0.toString());
		params.put("msgCategory", "1");
		params.put("userId", user.getId());
		return VerifyUtil.lenCheck(params.get("title"), 100) ? PageResult.failed("标题长度超过100字符！") : this.bizContentService.listData(params);
	}

	@ApiOperation("新增或修改文章管理")
	@PostMapping({"/saveOrUpdate"})
	public Result saveOrUpdateBizContent(@RequestBody @Valid BizContent BizContent, @LoginUser User user) {
		BizContent.setTopTime(BizContent.getTopTime() == null ? new Date() : BizContent.getTopTime());
		BizContent.setAuthor(BizContent.getAuthor() == null ? user.getFullName() : BizContent.getAuthor());
		BizContent.setOrgId(user.getOrgCode() == null ? user.getOrgId() : user.getOrgCode());
		BizContent.setPublishTime(BizContent.getPublishTime() == null ? new Date() : BizContent.getPublishTime());
		BizContent.setPublishUserId(user.getId());
		if (StringUtils.isBlank(BizContent.getId())) {
			BizContent.setCreateBy(user.getId());
			BizContent.setCreateTime(new Date());
			this.bizContentService.saveBizContent(BizContent);
			return Result.succeed("操作成功");
		} else {
			BizContent.setUpdateBy(user.getId());
			BizContent.setUpdateTime(new Date());
			this.bizContentService.upDateBizContent(BizContent);
			return Result.succeed("操作成功");
		}
	}

	@ApiOperation("通过id删除文章管理")
	@RequestMapping(value = {"/delete"}, method = {RequestMethod.POST})
	@CspOperLog(description = "文章管理-通过id删除文章管理", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.DELETE)
	public Result<BizContent> delete(@RequestParam(name = "id", required = true) String id) {
		BizContent BizContent = this.bizContentService.getById(id);
		if (BizContent == null) {
			return Result.failed("未找到对应实体");
		} else {
			boolean ok = this.bizContentService.removeById(BizContent);
			return ok ? Result.succeed("删除成功!") : Result.failed("删除失败!");
		}
	}

	@ApiOperation("通过id查询文章管理")
	@RequestMapping(value = {"/queryById"}, method = {RequestMethod.GET})
	@CspOperLog(description = "文章管理-通过id查询文章管理", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
	public Result<BizContent> queryById(@RequestParam(name = "id", required = true) String id) {
		BizContent BizContent = this.bizContentService.getById(id);

		QueryWrapper<BizContentFile> fileQueryWrapper = new QueryWrapper<>();
		fileQueryWrapper.eq("carousel_image_id", BizContent.getId());
		List<BizContentFile> list = BizContentFileService.list(fileQueryWrapper);
		if (list != null && list.size() > 0) {
			BizContent.setBizContentFile(list);
		}
		return BizContent == null ? Result.failed("未找到对应实体") : Result.succeed(BizContent);
	}

	@ApiOperation("文章点赞api")
	@RequestMapping(value = {"/contentLikes"}, method = {RequestMethod.POST})
	@CspOperLog(description = "文章管理-点赞api", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.DELETE)
	public Result<BizContent> contentLikes(@RequestParam(name = "contentId") String contentId) {
		BizContent content = this.bizContentService.getById(contentId);
		if (content == null) {
			return Result.failed("未找到对应文章");
		} else {
			boolean ok = this.bizContentService.contentLikes(content);
			return ok ? Result.succeed("点赞成功!") : Result.failed("点赞失败!");
		}
	}

	@ApiOperation("文章分享api")
	@RequestMapping(value = {"/contentShares"}, method = {RequestMethod.POST})
	@CspOperLog(description = "文章管理-分享api", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.DELETE)
	public Result<BizContent> contentShares(@RequestParam(name = "contentId") String contentId) {
		BizContent content = this.bizContentService.getById(contentId);
		if (content == null) {
			return Result.failed("未找到对应文章");
		} else {
			boolean ok = this.bizContentService.contentShares(content);
			return ok ? Result.succeed("分享成功!") : Result.failed("分享失败!");
		}
	}

}
