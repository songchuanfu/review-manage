package com.yirong.review.controller;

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
import com.yirong.review.entity.AnnocemRecord;
import com.yirong.review.service.IAnnocemRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Map;

/**
 * 消息记录表
 *
 * @author songchuanfu
 * @date 2024年4月26日15:47:54
 **/

@RestController
@RequestMapping({"/annocem_record"})
@Api(tags = {"消息记录模块api"})
public class AnnocemRecordController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(AnnocemRecordController.class);
    @Autowired
    private IAnnocemRecordService AnnocemRecordService;

    public AnnocemRecordController() {
    }

    @ApiOperation("消息记录分页列表查询")
    @RequestMapping(value = {"/list"}, method = {RequestMethod.GET})
    @CspOperLog(description = "分页列表查询", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public PageResult<AnnocemRecord> queryPageList(@RequestParam Map<String, Object> params) {
        params.put("delFlag", CommonConstant.DEL_FLAG_0.toString());
        params.put("msgCategory", "1");
        return VerifyUtil.lenCheck(params.get("title"), 100) ? PageResult.failed("标题长度超过100字符！") : this.AnnocemRecordService.listData(params);
    }

    @ApiOperation("新增或修改消息记录")
    @PostMapping({"/saveOrUpdate"})
    public Result saveOrUpdateAnnocemRecord(@RequestBody @Valid AnnocemRecord AnnocemRecord, @LoginUser User user) {
        if (StringUtils.isBlank(AnnocemRecord.getId())) {
            AnnocemRecord.setCreateBy(user.getId());
            AnnocemRecord.setCreateTime(new java.util.Date());
            this.AnnocemRecordService.saveAnnocemRecord(AnnocemRecord);
            return Result.succeed("操作成功");
        } else {
            AnnocemRecord.setUpdateBy(user.getId());
            AnnocemRecord.setUpdateTime(new java.util.Date());
            this.AnnocemRecordService.upDateAnnocemRecord(AnnocemRecord);
            return Result.succeed("操作成功");
        }
    }

    @ApiOperation("通过id删除消息记录")
    @RequestMapping(value = {"/delete"}, method = {RequestMethod.POST})
    @CspOperLog(description = "消息记录-通过id删除消息记录", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.DELETE)
    public Result<AnnocemRecord> delete(@RequestParam(name = "id", required = true) String id) {
        AnnocemRecord AnnocemRecord = this.AnnocemRecordService.getById(id);
        if (AnnocemRecord == null) {
            return Result.failed("未找到对应实体");
        } else {
            boolean ok = this.AnnocemRecordService.removeById(AnnocemRecord);
            return ok ? Result.succeed("删除成功!") : Result.failed("删除失败!");
        }
    }

    @ApiOperation("通过id查询消息记录")
    @RequestMapping(value = {"/queryById"}, method = {RequestMethod.GET})
    @CspOperLog(description = "消息记录-通过id查询消息记录", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public Result<AnnocemRecord> queryById(@RequestParam(name = "id", required = true) String id) {
        AnnocemRecord AnnocemRecord = this.AnnocemRecordService.getById(id);
        return AnnocemRecord == null ? Result.failed("未找到对应实体") : Result.succeed(AnnocemRecord);
    }


}
