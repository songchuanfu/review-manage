package com.yirong.review.util;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.FileBizType;
import com.yirong.review.entity.FileConfig;
import com.yirong.review.constant.AbstractOpenProvince;
import com.yirong.review.constant.GlobalConstant;
import com.yirong.review.dao.FileBizTypeDao;
import com.yirong.review.dao.FileConfigDao;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class FileValidateUtils {

    @Autowired
    private AbstractOpenProvince abstractOpenProvince;

    @Autowired
    private FileBizTypeDao fileBizTypeDao;

    @Autowired
    private FileConfigDao fileConfigDao;


    /**
     * 根据是否开启省网开启获取业务类型表的配置
     * @param bizName 业务值
     * @param request
     * @return
     */
    public Result<FileBizType> validateBizName(String bizName, HttpServletRequest request) {
        if (StringUtils.isBlank(bizName)) {
            return Result.failed("参数【" + GlobalConstant.FILE_BIZ_NAME + "】必填项");
        }
        //获取用户对应的网省
        Map<String, Object> map = abstractOpenProvince.getParamMap(request);
        map.put("fileValue", bizName);
        List<FileBizType> fileBizTypeList = fileBizTypeDao.findList(map);
        if (fileBizTypeList == null || fileBizTypeList.size() <= 0) {
            return Result.failed("【" + bizName + "】业务未配置");
        }
        FileBizType fileBizType = fileBizTypeList.get(0);
        return Result.succeed(fileBizType);

    }

    /**
     * 校验文件是否符合要求
     * @param fileType  文件类型，图片 1 、视频 3、音频 8、文件 4
     * @param fileBizType 业务配置实体类
     * @param fileExt 文件后缀
     * @param fileSize 文件大小
     * @return
     */
    public Result<FileConfig> validateFile(String fileType, FileBizType fileBizType, String fileExt, long fileSize) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("fileType", fileType);
        params.put("bizId", fileBizType.getId());
        Page<FileConfig> page = new Page<FileConfig>(1, 1);
        List<FileConfig> list = fileConfigDao.findList(page, params);
        FileConfig fileConfig = null;
        if (list != null && list.size() > 0) {
            fileConfig =  list.get(0);
        }
        if (fileConfig == null) {
            return Result.failed("【" + fileBizType.getFileValue() + "】业务没有相关的配置项值");
        }
        if (fileConfig.getAllowFiles() != null) {
            if (!fileConfig.getAllowFiles().contains(fileExt)) {
                return Result.failed("文件类型【" + fileExt + "】不允许上传");
            }
        } else {
            log.warn("上传文件扩展名未限制");
        }

        //文件最大限制
        long maxAllowSize = fileConfig.getMaxSize() * 1024 * 1024;
        if (fileSize > maxAllowSize) {
            return Result.failed("文件超过最大限制【" + maxAllowSize + "】 ");
        }
        return Result.succeed(fileConfig);
    }

    /**
     * 用文件后缀（以.开头）校验文件是否符合要求
     * @param fileBizType 业务配置实体类
     * @param fileExt 文件后缀
     * @param fileSize 文件大小
     * @return
     */
    public Result<FileConfig> validateFile(FileBizType fileBizType, String fileExt, long fileSize) {
        List<FileConfig> list = fileConfigDao.findByBizIdAndAllows(fileBizType.getId(),fileExt);
        FileConfig fileConfig = null;
        if (list != null && list.size() > 0) {
            fileConfig =  list.get(0);
        }
        if (fileConfig == null) {
            return Result.failed("【" + fileBizType.getFileValue() + "】业务没有相关的配置项值");
        }
        if (fileConfig.getAllowFiles() != null) {
            if (!fileConfig.getAllowFiles().contains(fileExt)) {
                return Result.failed("文件类型【" + fileExt + "】不允许上传");
            }
        } else {
            log.warn("上传文件扩展名未限制");
        }

        //文件最大限制
        long maxAllowSize = fileConfig.getMaxSize() * 1024l * 1024l;
        if (fileSize > maxAllowSize) {
            return Result.failed("文件超过最大限制【" + maxAllowSize + "】 ");
        }
        return Result.succeed(fileConfig);
    }
}
