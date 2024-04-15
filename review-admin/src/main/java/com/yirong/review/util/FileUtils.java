package com.yirong.review.util;

import cn.hutool.core.date.DateUtil;
import com.yirong.review.constant.EditorFileEnum;
import org.apache.commons.io.FilenameUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.Date;
import java.util.Map;


public class FileUtils {



    /**
     * 获取未加上根目录的目录
     * @param fileBizType 业务类型
     * @param typeCode 文件类型编码
     * @return
     */
    public static String getFilePath(String fileBizType,Integer typeCode){
        return fileBizType + "/" + EditorFileEnum.getPath(typeCode) + "/" + DateUtil.format(new Date(),"yyyy/MM/dd/");
    }

    /**
     * 获取加上根目录的目录
     * @param rootPath 根目录在配置文件里的目录
     * @param fileBizType 精力类型
     * @param typeCode  文件类型编码
     * @return
     */
    public static String getFileDir(String rootPath,String fileBizType,Integer typeCode){
        String filePath = getFilePath(fileBizType,typeCode);
        return getFileDir(rootPath,filePath);
    }

    /**
     * 获取加上根目录的目录
     * @param rootPath 根目录在配置文件里的目录
     * @param filePath 未加上根目录的目录
     * @return
     */
    public static String getFileDir(String rootPath,String filePath){
        rootPath = rootPath == null ? "/" : !rootPath.endsWith("/") ? (rootPath + "/") : rootPath;
        return rootPath + filePath;
    }

    /**
     * 获取文件名，整个系统里都按这个规则来命名
     * @param fileExt  后缀
     * @return
     */
    public static String getFileName(String fileExt){
        if(fileExt.contains(".")){
            return DateUtil.format(new Date(), "yyyyMMddHHmmssSSS") + String.format("%03d", getmicTime() % 1000)  + fileExt;

        }else{
            return DateUtil.format(new Date(), "yyyyMMddHHmmssSSS") + String.format("%03d", getmicTime() % 1000) + "." + fileExt;

        }
    }

    /**
     * 获取File
     * @param fileDir 加上根目录的目录
     * @param fileName 文件名
     * @return
     */
    public static File getFile(String fileDir,String fileName){
        File outFile = fileDir.contains(":") ? new File(fileDir + fileName) : new File(File.listRoots()[0], fileDir + fileName);
        if (!outFile.getParentFile().exists()) {
            outFile.getParentFile().mkdirs();
        }
        return outFile;
    }

    /**
     * 获取File
     * @param rootPath 根目录
     * @param filePath 未加上根目录的目录
     * @param fileName 文件名
     * @return
     */
    public static File getFile(String rootPath,String filePath,String fileName){
        String fileDir = getFileDir(rootPath,filePath);
        File outFile = fileDir.contains(":") ? new File(fileDir + fileName) : new File(File.listRoots()[0], fileDir + fileName);
        if (!outFile.getParentFile().exists()) {
            outFile.getParentFile().mkdirs();
        }
        return outFile;
    }

    /**
     * 统一获取文件的后缀方法
     * @param filename
     * @return
     */
    public static String getFileExt(String filename){
        return FilenameUtils.getExtension(filename).toLowerCase();
    }


    private static Long getmicTime() {
        Long cutime = System.currentTimeMillis() * 1000; // 微秒
        Long nanoTime = System.nanoTime(); // 纳秒
        return cutime + (nanoTime - nanoTime / 1000000 * 1000000) / 1000;
    }


    /**
     * 获取文件详情
     *
     * @param request
     * @return
     */
    public static MultipartFile getMultipartFile(HttpServletRequest request) {
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        Map<String, MultipartFile> files = multipartRequest.getFileMap();
        if (files != null && !files.isEmpty()) {
            for (Map.Entry<String, MultipartFile> entry : files.entrySet()) {
                MultipartFile file = entry.getValue();
                if (file != null && !file.isEmpty()) {
                    return file;
                }
            }
        }
        return null;
    }

}
