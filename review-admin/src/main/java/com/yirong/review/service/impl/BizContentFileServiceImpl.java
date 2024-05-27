package com.yirong.review.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.internal.OSSHeaders;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectResult;
import com.aliyun.oss.model.StorageClass;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.service.impl.BaseServiceImpl;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.constant.GlobalConstant;
import com.yirong.review.dao.BizContentFileDao;
import com.yirong.review.entity.BizContentFile;
import com.yirong.review.properties.FileServerProperties;
import com.yirong.review.service.IBizContentFileService;
import com.yirong.review.util.DownloadUtils;
import com.yirong.review.util.FileUtils;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URLEncoder;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
@Slf4j
@Service
public class BizContentFileServiceImpl extends BaseServiceImpl<BizContentFileDao, BizContentFile> implements IBizContentFileService {
    @Autowired
    private BizContentFileDao BizContentFileDao;

    @Value("${review.file.dir}")
    private String fileDir;

    /**
     * 需要将图片后缀转换成png的格式
     */
    @Value("#{'${review.file.switch-format}'.split(',')}")
    private List<String> needToSwitchFormatfileExts;

    @Value("${review.file.proxy-pass}")
    private String proxyPass;


    @Autowired
    private FileServerProperties fileProperties;

    @Override
    public BizContentFile uploadFile(InputStream inputStream, BizContentFile BizContentFile, User user) {
        Result<?> result;
        String type = fileProperties.getType();
        String accessKeyId = fileProperties.getOss().getAccessKeyId();
        if(type.equals("disk")){ //disk文件上传
            result = this.uploadByStream(inputStream, BizContentFile);
        }else{
            //oss
            result = this.uploadByStreamOss(inputStream, BizContentFile);
        }

        if (result.getCode() == 0) {
            if (StringUtils.isNotBlank(BizContentFile.getId())) {
                this.baseMapper.updateById(BizContentFile);
            } else {
                this.baseMapper.insert(BizContentFile);
            }
        }
        return BizContentFile;
    }

    @Override
    public Boolean deleteFile(String id) {
        BizContentFile fileInfo = BizContentFileDao.selectById(id);
        BizContentFileDao.deleteById(id);
        if (this.deleteFile(fileInfo)) {
            return true;
        }else{
            log.error("删除失败fileid=" +id + ", fileInfo.getFilePath()="+fileInfo.getFilePath());
        }
        return false;
    }

    protected Boolean deleteFile(BizContentFile fileInfo) {
        fileDir = fileDir.endsWith("/") ? fileDir : fileDir + File.separator;
        if (fileInfo != null && !StrUtil.isBlank(fileInfo.getFilePath())) {
            File file = fileDir.contains(":") ? new File(fileDir + fileInfo.getFilePath()) : new File(File.listRoots()[0] + fileDir + fileInfo.getFilePath());
            return file.delete();
        }
        return false;
    }

    @Override
    public void downloadFile(String id, HttpServletRequest request, HttpServletResponse response) {
        byte[] b = {};
        String zipName = null;
        String[] ids = StringUtils.isNotEmpty(id) ? id.split(",") : null;

        if (ids != null && ids.length == 1) {
            BizContentFile fileInfo = BizContentFileDao.selectById(ids[0]);
            zipName = fileInfo.getOrigName() == null ? fileInfo.getFileName() : fileInfo.getOrigName();
            b = this.downloadFileByte(fileInfo);
        } else if (ids != null && ids.length > 1) {
            zipName = "附件资源_" + new Date().getTime() + ".zip";
            b = this.getDownloadZip(ids);
        }
        try {
            // 解决不同浏览器下载文件名中文乱码
            String userAgent = request.getHeader("USER-AGENT");
            if (StringUtils.contains(userAgent, "MSIE")) {// IE浏览器
                zipName = URLEncoder.encode(zipName, "UTF8");
            } else if (StringUtils.contains(userAgent, "Mozilla")) {// Google,Firefox浏览器
                zipName = new String(zipName.getBytes(), "ISO8859-1");
            } else {
                zipName = URLEncoder.encode(zipName, "UTF8");// other浏览器
            }
            response.reset();
            response.setHeader("Content-Disposition", "attachment; filename=\"" + zipName + "\"");
            response.addHeader("Content-Length", "" + b.length);
            response.setContentType("application/octet-stream; charset=UTF-8");
            IOUtils.write(b, response.getOutputStream());
        } catch (Exception e) {
            log.error("附件资源下载失败", e);
        }
    }

    /**
     * 获取zip
     *
     * @param ids
     * @return
     */
    private byte[] getDownloadZip(String[] ids) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream(); ZipOutputStream zip = new ZipOutputStream(out);) {
            for (int i = 0; i < ids.length; i++) {
                BizContentFile fileInfo = BizContentFileDao.selectById(ids[i]);
                String fileName = fileInfo.getOrigName() == null ? fileInfo.getFileName() : fileInfo.getOrigName();
                zip.putNextEntry(new ZipEntry((i + 1) + "、" + fileName));
                byte[] data = this.downloadFileByte(fileInfo);
                IOUtils.write(data, zip);
            }
            zip.closeEntry();
            zip.close();
            return out.toByteArray();
        } catch (IOException e) {
            log.error("打包文件成zip下载错误", e);
        }
        return null;
    }

    protected byte[] downloadFileByte(BizContentFile fileInfo) {
        InputStream in = this.downloadFile(fileInfo);
        byte[] b = new DownloadUtils() {
            @Override
            public void onProgress(float progress, long total) {

            }
        }.download(in);
        return b;
    }

    protected InputStream downloadFile(BizContentFile fileInfo) {

        if (fileInfo == null || StringUtils.isEmpty(fileInfo.getFilePath())) {
            return null;
        }
        String filePath = fileInfo.getFilePath();
        fileDir = fileDir == null ? "/" : !fileDir.endsWith("/") ? (fileDir + "/") : fileDir;
        File inFile = fileDir.contains(":") ? new File(fileDir + filePath) : new File(File.listRoots()[0], fileDir + filePath);
        if (!inFile.exists()) {
            return null;
        }
        try {
            return new FileInputStream(inFile.getAbsoluteFile());
        } catch (FileNotFoundException e) {
            log.error("文件下载失败: ", e);
        }
        return null;
    }

    //disk本地存储
    protected Result<?> uploadByStream(InputStream inputStream, BizContentFile fileInfo) {
        String tmpTaskpublish = "taskpublish";
        if (StringUtils.isNotBlank(fileInfo.getFileType())){
            if ("BizContentFile".equals(fileInfo.getFileType())){
                tmpTaskpublish = "taskpublish";
            }else if ("makeFile".equals(fileInfo.getFileType())){
                tmpTaskpublish = "makepublish";
            }else if ("makeBackFile".equals(fileInfo.getFileType())){
                tmpTaskpublish = "makeback";
            }
        }

        String filePath = tmpTaskpublish + "/" + DateUtil.format(new Date(),"yyyy/MM/dd/");
        // 文件名称统一改成时间格式并以微秒显示
        String fileName = FileUtils.getFileName(fileInfo.getFileExt());

        String pfileDir = FileUtils.getFileDir(fileDir, filePath);
        // 判断图片 是否需要转换
        String suffix = fileInfo.getFileExt().toUpperCase();
        if (needToSwitchFormatfileExts.contains(suffix.trim())) {
            fileInfo.setFileExt("png");
        }

        fileInfo.setFileName(fileName);
        fileInfo.setFilePath(filePath + fileName);
        fileInfo.setUrl(proxyPass + filePath + fileName);
        fileInfo.setUploadUrl(proxyPass + filePath + fileName);
        //存储文件
        File outFile = FileUtils.getFile(pfileDir, fileName);
        if (needToSwitchFormatfileExts.contains(suffix.trim())) {
            this.modifyImageFormat(inputStream, outFile);
        } else {
            this.convertStreamToFile(inputStream, outFile);
        }
//        this.convertImageThumbnail(fileInfo, outFile,fileDir);

        return Result.succeed(fileInfo);
    }



    private Result<?> uploadByStreamOss(InputStream inputStream, BizContentFile fileInfo) {
        String tmpTaskpublish = "taskpublish";
        if (StringUtils.isNotBlank(fileInfo.getFileType())){
            if ("BizContentFile".equals(fileInfo.getFileType())){
                tmpTaskpublish = "taskpublish";
            }else if ("makeFile".equals(fileInfo.getFileType())){
                tmpTaskpublish = "makepublish";
            }else if ("makeBackFile".equals(fileInfo.getFileType())){
                tmpTaskpublish = "makeback";
            }
        }

        String filePath = tmpTaskpublish + "/" + DateUtil.format(new Date(),"yyyy/MM/dd/");
        // 文件名称统一改成时间格式并以微秒显示
        String fileName = FileUtils.getFileName(fileInfo.getFileExt());
        // 判断图片 是否需要转换
        String suffix = fileInfo.getFileExt().toUpperCase(Locale.ENGLISH);
        if (needToSwitchFormatfileExts.contains(suffix.trim())) {
            fileInfo.setFileExt("png");
        }

        fileInfo.setFileName(fileName);
        fileInfo.setFilePath(filePath + fileName);
        if(log.isInfoEnabled()) {
            log.info("======rmt-uploadByStream=======fileProperties.getOss:{}", fileProperties.getOss().getNginxProxy());
        }
        if (fileProperties.getOss().getNginxProxy()) {
            fileInfo.setUrl(fileProperties.getOss().getNginxProxyPass() + filePath + fileName);
        } else {
            fileInfo.setUrl(filePath + fileName);
        }


        fileInfo.setFileName(fileName);
        fileInfo.setFilePath(filePath + fileName);
        fileInfo.setUploadUrl(fileProperties.getOss().getNginxProxyPass() + filePath + fileName);


        String bucketName = fileProperties.getOss().getBucketName();
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setHeader(OSSHeaders.OSS_STORAGE_CLASS, StorageClass.Standard.toString());//标准存储
        metadata.setObjectAcl(CannedAccessControlList.PublicRead);//公共读
        String contentType = this.getImageContentType(fileInfo.getFileExt());
        if(StringUtils.isNotEmpty(contentType)) {
            metadata.setContentType(contentType);
        }
        String endpoint = fileProperties.getOss().getEndpoint();
        String accessKeyId = fileProperties.getOss().getAccessKeyId();
        String accessKeySecret = fileProperties.getOss().getAccessKeySecret();
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        try {
            PutObjectResult result = ossClient.putObject(bucketName, fileInfo.getFilePath(), inputStream, metadata);
            if(result != null) {
                if(log.isInfoEnabled()) {
                    log.info("ETag=" + result.getETag() + "\tVersionId=" + result.getVersionId());
                }
                if(result.getResponse() != null) {
                    if(log.isInfoEnabled()) {
                        log.info("Status=" + result.getResponse().getStatusCode() + "\tError=" + result.getResponse().getErrorResponseAsString());
                    }
                }
            }
        }catch (Exception e) {
            if(log.isErrorEnabled()) {
                log.error("上传文件失败", e);
            }
            return Result.failed("上传文件失败");
        }finally {
            ossClient.shutdown();
        }

        return Result.succeed(fileInfo);

    }
    private String getImageContentType(String fileExt) {
        String contentType = "";
        switch (fileExt) {
            case "bmp":
                contentType = "image/bmp";
                break;
            case "gif":
                contentType = "image/gif";
                break;
            case "svg":
                contentType = "image/svg+xml";
                break;
            case "jpeg":
            case "jpg":
            case "png":
                contentType = "image/jpg";
                break;
            case "pdf":
                contentType = "application/pdf";
                break;
            default:
                break;
        }
        return contentType;
    }

    /**
     * 修改图片的媒体类型
     */
    private void modifyImageFormat(InputStream in, File file) {
        BufferedImage bufferedImg;
        try {
            bufferedImg = ImageIO.read(in);
            ImageIO.write(bufferedImg, "png", file);
        } catch (IOException e) {
            log.error("修改图片的媒体类型失败", e);
        }finally {
            this.closeStream(in);
        }
    }

    /**
     * 关闭文件流
     * @param closeable
     */
    private void closeStream(Closeable closeable) {
        if(closeable != null) {
            try {
                closeable.close();
            } catch (IOException e) {
                log.error("关闭文件流失败", e);
            }
        }
    }

    /**
     * 存储文件
     * @param in
     * @param file
     */
    private void convertStreamToFile(InputStream in, File file) {
        FileOutputStream out = null;
        try {
            int index;
            byte[] bytes = new byte[1024];
            out = new FileOutputStream(file.getAbsoluteFile());
            while ((index = in.read(bytes)) != -1) {
                out.write(bytes, 0, index);
                out.flush();
            }
        } catch (Exception e) {
            Result.failed("上传失败");
        } finally {
            this.closeStream(out);
            this.closeStream(in);
        }
    }

    /**
     * 将图片转存缩略图
     * @param fileInfo
     * @param file
     */
    private void convertImageThumbnail(BizContentFile fileInfo, File file,String pfileDir) {
        if(file == null || fileInfo == null || StringUtils.isEmpty(fileInfo.getFileExt()) || "png,jpg,jpeg,bmp,svg,gif".indexOf(fileInfo.getFileExt().toLowerCase()) == -1) {
            return;
        }
        String tmpTaskpublish = "taskpublish";
        if (StringUtils.isNotBlank(fileInfo.getFileType())){
            if ("BizContentFile".equals(fileInfo.getFileType())){
                tmpTaskpublish = "taskpublish";
            }else if ("makeFile".equals(fileInfo.getFileType())){
                tmpTaskpublish = "makepublish";
            }
        }
        FileInputStream fileInputStream = null;
        String filePath = tmpTaskpublish + "/" + DateUtil.format(new Date(),"yyyy/MM/dd/");

//        pfileDir = FileUtils.getFileDir(pfileDir, filePath);
        try {
            fileInputStream = new FileInputStream(file.getAbsoluteFile());
            BufferedImage bufferedImage = ImageIO.read(fileInputStream);
            if(null != bufferedImage) {
//                fileInfo.setFileWidth(bufferedImage.getWidth());
//                fileInfo.setFileHeight(bufferedImage.getHeight());
                // 注意使用该方法时输出的图片格式必须为jpg,否则效果不佳
                String thumbnailFileName = GlobalConstant.THUMBNAIL_PREFIX + file.getName().substring(0, file.getName().lastIndexOf(".")) + ".jpg";

                fileInfo.setThumbnailUrl(proxyPass + filePath + thumbnailFileName);

                File thumbnail = new File(pfileDir + thumbnailFileName);
                Thumbnails.of(file).scale(1f).outputQuality(0.25f).toFile(thumbnail);
            }
        } catch (Exception e) {
            log.error("将图片转存缩略图失败", e);
        }finally {
            this.closeStream(fileInputStream);
        }
    }
}
