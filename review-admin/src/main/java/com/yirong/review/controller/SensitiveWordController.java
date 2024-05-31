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
import com.yirong.review.entity.SensitiveWord;
import com.yirong.review.service.ISensitiveWordService;
import com.yirong.review.util.sensi.SensitiveFilter;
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
 * 敏感词管理
 *
 * @author songchuanfu
 * @date 2024/04/19 16:20
 **/

@RestController
@RequestMapping({"/sensitive_word"})
@Api(tags = {"敏感词管理模块api"})
public class SensitiveWordController extends BaseController {
    private static final Logger log = LoggerFactory.getLogger(SensitiveWordController.class);
    @Autowired
    private ISensitiveWordService sensitiveWordService;

    public SensitiveWordController() {
    }

    @ApiOperation("敏感词分页列表查询")
    @RequestMapping(value = {"/list"}, method = {RequestMethod.GET})
    @CspOperLog(description = "分页列表查询", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public PageResult<SensitiveWord> queryPageList(@RequestParam Map<String, Object> params) {
        params.put("delFlag", CommonConstant.DEL_FLAG_0.toString());
        params.put("msgCategory", "1");
        return VerifyUtil.lenCheck(params.get("title"), 100) ? PageResult.failed("标题长度超过100字符！") : this.sensitiveWordService.listData(params);
    }

    @ApiOperation("新增或修改敏感词")
    @PostMapping({"/saveOrUpdate"})
    public Result saveOrUpdateSensitiveWord(@RequestBody @Valid SensitiveWord sensitiveWord, @LoginUser User user) {
        if (StringUtils.isBlank(sensitiveWord.getId())) {
            sensitiveWord.setCreateBy(user.getId());
            sensitiveWord.setCreateTime(new Date());
            this.sensitiveWordService.saveSensitiveWord(sensitiveWord);
            return Result.succeed("操作成功");
        } else {
            sensitiveWord.setUpdateBy(user.getId());
            sensitiveWord.setUpdateTime(new Date());
            this.sensitiveWordService.upDateSensitiveWord(sensitiveWord);
            return Result.succeed("操作成功");
        }
    }

    @ApiOperation("通过id删除敏感词")
    @RequestMapping(value = {"/delete"}, method = {RequestMethod.POST})
    @CspOperLog(description = "敏感词管理-通过id删除敏感词", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.DELETE)
    public Result<SensitiveWord> delete(@RequestParam(name = "id", required = true) String id) {
        SensitiveWord sensitiveWord = this.sensitiveWordService.getById(id);
        if (sensitiveWord == null) {
            return Result.failed("未找到对应实体");
        } else {
            boolean ok = this.sensitiveWordService.removeById(sensitiveWord);
            return ok ? Result.succeed("删除成功!") : Result.failed("删除失败!");
        }
    }

    @ApiOperation("通过id查询敏感词")
    @RequestMapping(value = {"/queryById"}, method = {RequestMethod.GET})
    @CspOperLog(description = "敏感词管理-通过id查询敏感词", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.QUERY)
    public Result<SensitiveWord> queryById(@RequestParam(name = "id", required = true) String id) {
        SensitiveWord sensitiveWord = this.sensitiveWordService.getById(id);
        return sensitiveWord == null ? Result.failed("未找到对应实体") : Result.succeed(sensitiveWord);
    }

    @ApiOperation("校验敏感词")
    @RequestMapping(value = {"/checkSensitiveWord"}, method = {RequestMethod.GET})
    public Result checkSensitiveWord(@RequestParam(name = "commentTxt", required = false) String commentTxt) {

        if(StringUtils.isNotBlank(commentTxt)){
            try {
                // 使用默认单例（加载默认词典）
                SensitiveFilter filter = SensitiveFilter.DEFAULT;
                // 向过滤器增加词
                List<SensitiveWord> list = sensitiveWordService.list();
                for (SensitiveWord sensitiveWord : list) {
                    filter.put(sensitiveWord.getSensitiveWordName());
                }
                // 进行过滤
                String filted = filter.filter(commentTxt, '*');
                // 如果未过滤，则返回输入的String引用
                if(!commentTxt.equals(filted)){
                    // 句子中有敏感词
                    log.error("评论内容含有敏感词，请修改后重新提交: " + commentTxt);
                    return Result.failed("评论内容含有敏感词，请修改后重新提交！");
                }
            }catch (Exception e){
                log.error("敏感词加载失败: " + e.getMessage());
            }
            return Result.succeed("评论内容无敏感词！");
        }

        return null;
    }

}
