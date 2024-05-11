package com.yirong.review.service;


import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.service.IBaseService;
import com.yirong.review.entity.BizContentFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;


public interface IBizContentFileService extends IBaseService<BizContentFile> {

    /**
     * 通用文件上传服务
     * @return
     * @throws Exception
     */
    public BizContentFile uploadFile(InputStream inputStream, BizContentFile BizContentFile, User user);

    /**
     * 删除文件
     * @param id
     * @return
     */
    public Boolean deleteFile(String id);

    /**
     * 下载文件
     * @return
     */
    public void downloadFile(String id, HttpServletRequest request, HttpServletResponse response);

}
