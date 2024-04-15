package com.yirong.review.service;


import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.service.IBaseService;
import com.yirong.review.entity.TaskBackFile;
import com.yirong.review.entity.TaskFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;


public interface ITaskBackFileService extends IBaseService<TaskBackFile> {

    /**
     * 通用文件上传服务
     * @param request
     * @return
     * @throws Exception
     */
    public TaskBackFile uploadFile(InputStream inputStream, TaskBackFile taskBackFile, User user);

    /**
     * 删除文件
     * @param id
     * @return
     */
    public Boolean deleteFile(String id,String excuteBackTable);

    /**
     * 下载文件
     * @param 多个文件下载id=id1,id2,id3
     * @return
     */
    public void downloadFile(String id, String excuteBackTable, HttpServletRequest request, HttpServletResponse response);

}
