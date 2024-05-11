package com.yirong.review.controller;


import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.annotation.LoginUser;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.service.AbstractAdminService;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.annotation.FileCheckAnnotation;
import com.yirong.review.constant.GlobalConstant;
import com.yirong.review.entity.BizContentFile;
import com.yirong.review.service.IBizContentFileService;
import com.yirong.review.util.FileUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;

/**
 * @author hmq
 * @Company 福建亿榕信息技术有限公司
 * @since 2022/4/1
 */

@Api(tags = "上传文件相关接口")
@Slf4j
@RestController
@RequestMapping("/bizContentFile")
public class BizContentFileController {

    @Autowired
    private AbstractAdminService adminService;


    @Autowired
    private IBizContentFileService BizContentFileService;



    /**
     * 文件上传服务
     *
     * @param request
     * @return
     * @throws IOException
     * @throws Exception
     */
    @ApiOperation(value = "文件上传", notes = "")
    @PostMapping("/upload")
    @FileCheckAnnotation
    @CspOperLog(description = "文件上传", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.UPLOAD)
    public Result<?> upload(@LoginUser(isFull = true) User user, HttpServletRequest request) throws IOException {
        user = adminService.findByUserName(user.getUserName());
        MultipartFile file = FileUtils.getMultipartFile(request);
        BizContentFile fileInfo = this.initFileInfo(file, request);
        fileInfo.setCreateBy(user.getId());
        InputStream in = file.getInputStream();
        fileInfo = BizContentFileService.uploadFile(in, fileInfo, user);
        if(fileInfo != null && StringUtils.isNotEmpty(fileInfo.getId())) {
            return Result.succeed(fileInfo);
        }else {
            return Result.failed("上传失败");
        }
    }

    /**
     * 文件删除服务
     *
     * @param id
     * @return
     */
    @ApiOperation(value = "文件删除", notes = "")
    @PostMapping("/deleteFile")
    @CspOperLog(description = "文件删除", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.DELETE)
    public Result<?> deleteFile(@RequestParam String id) {
        if (BizContentFileService.deleteFile(id)) {
            return Result.succeed("删除成功");
        } else {
            return Result.succeed("删除失败");
        }
    }

    /**
     * 文件下载服务
     *
     * @param          多个文件下载id=id1,id2,id3
     * @param response
     * @throws Exception
     */
    @ApiOperation(value = "文件下载", notes = "")
    @GetMapping("/download")
    @CspOperLog(description = "文件下载", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.DOWNLOAD)
    public void downloadFile(@RequestParam String id, HttpServletRequest request, HttpServletResponse response) {
        BizContentFileService.downloadFile(id, request, response);
    }


    /**
     * 文件信息基本信息初始化
     *
     * @param request
     * @return
     * @throws IOException
     */
    private BizContentFile initFileInfo(MultipartFile file, HttpServletRequest request) throws IOException {
        BizContentFile fileInfo = new BizContentFile();
        fileInfo.setOrigName(file.getOriginalFilename());
        fileInfo.setFileSize(file.getSize());
        String bizName = request.getParameter(GlobalConstant.FILE_BIZ_NAME);
        fileInfo.setFileType(bizName);
        String fileExt = FilenameUtils.getExtension(file.getOriginalFilename()).toLowerCase();
        fileInfo.setFileExt(fileExt);
        return fileInfo;
    }

}
