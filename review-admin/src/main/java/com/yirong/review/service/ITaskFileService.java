package com.yirong.review.service;


import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.service.IBaseService;
import com.yirong.review.entity.TaskFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;


public interface ITaskFileService extends IBaseService<TaskFile> {

    /**
     * 通用文件上传服务
     * @param request
     * @return
     * @throws Exception
     */
    public TaskFile uploadFile(InputStream inputStream, TaskFile taskFile, User user);

    /**
     * 删除文件
     * @param id
     * @return
     */
    public Boolean deleteFile(String id);

    /**
     * 下载文件
     * @param 多个文件下载id=id1,id2,id3
     * @return
     */
    public void downloadFile(String id, HttpServletRequest request, HttpServletResponse response);

}
