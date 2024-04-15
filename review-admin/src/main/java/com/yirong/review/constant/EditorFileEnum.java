package com.yirong.review.constant;

/**
 * @author hmq
 * @Company 福建亿榕信息技术有限公司
 * @since 2022/4/1
 */
public enum  EditorFileEnum {

	IMAGE(true, "image", "imageAllowFiles", "uploadimage", "图片", 10, ".png,.jpg,.jpeg,.gif,.bmp", "", 1, "false", "upload", ""),
	SCRAWL(false, "image", "", "uploadscrawl", "涂鸦图片", 10, "", "", 2, "true", "upload", "scrawl"),
	/* SNAPSCREEN("截图工具",10,"","",1,"false","uploadimage",""), */
	VIDEO(true, "video", "videoAllowFiles", "uploadvideo", "视频", 10, ".mp4", "", 3, "", "upload", ""),
	CATCHER(false, "image", "catcherAllowFiles", "catchimage", "远程图片", 10, ".png,.jpg,.jpeg,.gif,.bmp", "127.0.0.1,localhost", 5, "", "source", "remote"),
	FILE(true, "file", "fileAllowFiles", "uploadfile", "文件", 10, ".rar,.zip,.tar,.gz,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.pdf,.txt,.md,.xml", "", 4, "false", "upload", ""),
	/* 6 目录图片 */
	/* 7 目录文件 */
	AUDIO(true, "music", "musicAllowFiles", "uploadmusic", "音频", 10, ".mp3,.wma,.wav,.amr", "", 8, "", "upload", ""),
	WORDTOHTML(true, "file", "wordAllowFiles", "wordtohtml", "导入文档", 5, ".docx", "", 9, "false", "textfile", "");

    EditorFileEnum(boolean isCommon,String path, String allowFilesName,String actionType,String fileType,int maxSize,String allowFiles, String filterIp,int typeCode,String isBase64,String fieldName,String filename){
        this.fileType = fileType;
        this.maxSize = maxSize;
        this.allowFiles = allowFiles;
        this.filerIp = filterIp;
        this.typeCode = typeCode;
        this.fieldName = fieldName;
        this.filename = filename;
        this.isBase64 = isBase64;
        this.actionType = actionType;
        this.allowFilesName = allowFilesName;
        this.path = path;
        this.isCommon = isCommon;
    }

    public static int getActionCode(String actionType){
        for(EditorFileEnum editorFileEnum : EditorFileEnum.values()){
            if(actionType.trim().equals(editorFileEnum.getActionType())){
                return editorFileEnum.getTypeCode();
            }
        }
        return 0;
    }

    public static String getPath(int typeCode){
        for(EditorFileEnum editorFileEnum : EditorFileEnum.values()){
            if(typeCode == editorFileEnum.getTypeCode()){
                return editorFileEnum.getPath();
            }
        }
        return "";
    }

    public static String getAllowFilesName(int typeCode){
        for(EditorFileEnum editorFileEnum : EditorFileEnum.values()){
            if(typeCode == editorFileEnum.getTypeCode()){
                return editorFileEnum.getAllowFilesName();
            }
        }
        return "";
    }

    private String path;

    private String actionType;

    private String allowFilesName;

    private boolean isCommon;

    public boolean isCommon() {
        return isCommon;
    }

    public void setCommon(boolean common) {
        isCommon = common;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getAllowFilesName() {
        return allowFilesName;
    }

    public void setAllowFilesName(String allowFilesName) {
        this.allowFilesName = allowFilesName;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    private String fileType;

    private int maxSize;

    private String  allowFiles;

    private String filerIp;

    private int typeCode;

    private String isBase64;

    private String fieldName;

    private String filename;

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public int getMaxSize() {
        return maxSize;
    }

    public void setMaxSize(int maxSize) {
        this.maxSize = maxSize;
    }

    public String  getAllowFiles() {
        return allowFiles;
    }

    public void setAllowFiles(String allowFiles) {
        this.allowFiles = allowFiles;
    }

    public String getFilerIp() {
        return filerIp;
    }

    public void setFilerIp(String filerIp) {
        this.filerIp = filerIp;
    }

    public int getTypeCode() {
        return typeCode;
    }

    public void setTypeCode(int typeCode) {
        this.typeCode = typeCode;
    }

    public String getIsBase64() {
        return isBase64;
    }

    public void setIsBase64(String isBase64) {
        this.isBase64 = isBase64;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }
}
