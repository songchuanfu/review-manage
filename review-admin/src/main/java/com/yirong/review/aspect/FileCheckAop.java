package com.yirong.review.aspect;

import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.FileBizType;
import com.yirong.review.entity.FileConfig;
import com.yirong.review.constant.GlobalConstant;
import com.yirong.review.util.FileValidateUtils;
import org.apache.commons.io.FilenameUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * @author hmq
 * @Company 福建亿榕信息技术有限公司
 * @since 2022/4/1
 */
@Aspect
@Component
public class FileCheckAop  {


    @Autowired
    private FileValidateUtils fileValidateUtils;


    @Pointcut(value = "@annotation(com.yirong.review.annotation.FileCheckAnnotation)")
    public void fileCheck(){};

    @Around("fileCheck()")
    public Object doBeFore(ProceedingJoinPoint joinPoint) throws Throwable {
    	FileConfig fileConfig = null;
        HttpServletRequest httpServletRequest = null;
        Object[] args = joinPoint.getArgs();
        for(Object arg : args){
            if(arg instanceof HttpServletRequest){
                httpServletRequest = (HttpServletRequest) arg;
                break;
            }
        }
        MultipartHttpServletRequest multipartHttpServletRequest = (MultipartHttpServletRequest) httpServletRequest;
        Map<String,MultipartFile> multipartFileMap = multipartHttpServletRequest.getFileMap();
        String bizName = multipartHttpServletRequest.getParameter(GlobalConstant.FILE_BIZ_NAME);
        Result<?> validateBizNameResult = fileValidateUtils.validateBizName(bizName, httpServletRequest);
        if(validateBizNameResult.getCode() != 0){
            return validateBizNameResult;
        }
        /*Map<String,Object> map = new HashMap<>();
        map.put("fileValue",bizName);
        //如果为true则开启根据省网区分配置执行以下语句
        if(openProvince){
            log.info("xfile已开启根据省网区分配置");
            String username = httpServletRequest.getHeader("x-user-header");
            User user = null;
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && !(authentication instanceof AnonymousAuthenticationToken) && authentication.getPrincipal() instanceof User) {
                user = (User)authentication.getPrincipal();
            }
            if (null == user) {
                user = this.adminService.selectByUserName(username);
            }
            if (null == user) {
                log.info("无法获取登录用户");
                return Result.failed("未获取到登录用户");
            }
            map.put("province",user.getProvince());
        }*/
        FileBizType fileBizType = (FileBizType) validateBizNameResult.getData();
        
        //遍历文件
        for(Map.Entry<String, MultipartFile> entry: multipartFileMap.entrySet()){
            MultipartFile multipartFile = entry.getValue();
            String fileType = "";
            String contentType = multipartFile.getContentType();
            if(contentType.contains("image")) {//图片
            	fileType = "图片";
            }else if (contentType.contains("video")) {//视频
            	fileType = "视频";
            }else if (contentType.contains("audio")) {//音频
            	fileType = "音频";
            }else {//文件
            	fileType = "文件";
            }
            String fileExt = FilenameUtils.getExtension(multipartFile.getOriginalFilename()).toLowerCase();
            Result<?> validateFileResult = fileValidateUtils.validateFile(fileType, fileBizType, fileExt, multipartFile.getSize());
            if(validateFileResult.getCode() != 0){
                return validateBizNameResult;
            }
            fileConfig = (FileConfig) validateFileResult.getData();
        }
//        httpServletRequest.setAttribute(GlobalConstant.FILE_TYPE_CODE,fileConfig.getTypeCode());
        return (Result<?>) joinPoint.proceed(args);
    }



}
