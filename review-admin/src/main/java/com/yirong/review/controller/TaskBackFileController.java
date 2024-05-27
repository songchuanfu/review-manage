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
import com.yirong.review.entity.TaskBackFile;
import com.yirong.review.entity.TaskBackFile;
import com.yirong.review.entity.TaskManage;
import com.yirong.review.service.ITaskBackFileService;
import com.yirong.review.service.ITaskBackFileService;
import com.yirong.review.service.ITaskManageService;
import com.yirong.review.util.FileUtils;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;

/**
 * @author hmq
 * @Company 福建亿榕信息技术有限公司
 * @since 2022/4/1
 */

@Api(tags = "反馈表上传文件相关接口")
@Slf4j
@RestController
@RequestMapping("/taskBackFile")
public class TaskBackFileController {

    @Autowired
    private AbstractAdminService adminService;
    @Autowired
    private ITaskManageService taskManageService;

    @Autowired
    private ITaskBackFileService taskBackFileService;



    /**
     * 文件上传服务
     *
     * @param request
     * @return
     * @throws IOException
     * @throws Exception
     */
    @PostMapping("/upload")
    @FileCheckAnnotation
    @CspOperLog(description = "文件上传", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.UPLOAD)
    public Result<?> upload(@LoginUser(isFull = true) User user,String taskid, HttpServletRequest request) throws IOException {
        TaskManage taskManage = taskManageService.getById(taskid);
        String excuteBackTable = taskManage.getExcuteBackTable();
        user = adminService.findByUserName(user.getUserName());
        MultipartFile file = FileUtils.getMultipartFile(request);
        TaskBackFile fileInfo = this.InitFileInfo(file, request);
        // fileInfo.setExcuteBackTable("rm_task_back_file_" + excuteBackTable);
        fileInfo.setExcuteBackTable("rm_task_back_file");
        fileInfo.setCreateBy(user.getId());
        fileInfo.setCreateTime(new Date());
        InputStream in = file.getInputStream();
        fileInfo = taskBackFileService.uploadFile(in, fileInfo, user);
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
    @PostMapping("/deleteFile")
    @CspOperLog(description = "文件删除", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.DELETE)
    public Result<?> deleteFile(@RequestParam String id,@RequestParam String taskid) {
        TaskManage taskManage = taskManageService.getById(taskid);
        String excuteBackTable = taskManage.getExcuteBackTable();
        // if (taskBackFileService.deleteFile(id,"rm_task_back_file_" + excuteBackTable)) {
        if (taskBackFileService.deleteFile(id,"rm_task_back_file")) {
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
    @GetMapping("/download")
    @CspOperLog(description = "文件下载", eventType = EventTypeEnum.BUSINESS, operEvent = OperEventEnum.DOWNLOAD)
    public void downloadFile(@RequestParam String id,@RequestParam String taskid, HttpServletRequest request, HttpServletResponse response) {
        TaskManage taskManage = taskManageService.getById(taskid);
        String excuteBackTable = taskManage.getExcuteBackTable();
        // taskBackFileService.downloadFile(id,"rm_task_back_file_" +excuteBackTable, request, response);
        taskBackFileService.downloadFile(id,"rm_task_back_file", request, response);
    }


    /**
     * 文件信息基本信息初始化
     *
     * @param request
     * @return
     * @throws IOException
     */
    private TaskBackFile InitFileInfo(MultipartFile file, HttpServletRequest request) throws IOException {
        TaskBackFile fileInfo = new TaskBackFile();
        fileInfo.setOrigName(file.getOriginalFilename());
        fileInfo.setFileSize(file.getSize());
        fileInfo.setFileType("taskBackFile");
        fileInfo.setFileSource("0");
        String fileExt = FilenameUtils.getExtension(file.getOriginalFilename()).toLowerCase();
        fileInfo.setFileExt(fileExt);
        return fileInfo;
    }

}
