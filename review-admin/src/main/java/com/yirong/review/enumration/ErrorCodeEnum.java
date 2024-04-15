package com.yirong.review.enumration;

import com.yirong.csp.common.utils.encrypt.SM2Util;

import java.util.Arrays;
import java.util.Objects;

public enum ErrorCodeEnum {

    NON_STATION_RESOURCES(101,"文件非站内资源"),
    SUCCESS(0,"发布成功"),
    FAILE(1,"发布失败"),
    CANCEL_SUCCESS(2,"取消发布成功"),
    TOP_SUCCESS(4, "置顶成功"),
    UNTOP_SUCCESS(6, "解顶成功"),
    CANCEL_FAILE(3,"取消发布失败"),
    TOP_FAILE(5, "置顶失败"),
    UNTOP_FAILE(7, "解顶失败"),
    OBTAIN_REMOTE_FILE_SUFFIX_ERROR(103,"获取远程文件的后缀失败"),
    OBTAIN_REMOTE_FILE_NAME_ERROR(104,"获取远程文件的文件名失败"),
    CONNECT_REMOTE_FILE_ERROR(105,"连接远程文件失败"),
    OBTAIN_REMOTE_FILE_STREAM_ERROR(106,"获取远程文件流失败"),
    UPLOAD_CONTENT_IMAGE_ERROR(251,"上传内容的图片出错"),
    PIC_UPLOAD_FAILE(252, "文件上传失败"),
    LOCAL_FILE(253,"生成本地文件错误"),
    FILE_SPLIT_ERROR(254,"文件分片失败"),
    TOKEN_ERROR(201,"token校验失败"),
    TOKEN_CACHE_ERROR(202,"从缓存中获取token失败！"),
    ACCOUNT_AUTHORIZATION(203,"token已过期，请重新授权"),
    ACCOUNT_EMPTY(204,"账号为空"),
    INSERT_INTRANET_FILE_TABLE_ERROR(251,"插入内网文件数据表失败"),
    SYSTEM_PARAMETERS_EMPTY(100,"系统异常");

    private int code;
    private String msg;

    private ErrorCodeEnum(int code, String msg){
        this.code = code;
        this.msg = msg;
    }

    public int getCode(){
        return code;
    }

    public String getMsg(){
        return msg;
    }
    public static ErrorCodeEnum getParametersDesc(int code) {
        return Arrays.stream(values()).filter(e -> Objects.equals(code, e.code)).findFirst().orElse(SYSTEM_PARAMETERS_EMPTY);
    }

    public static void main(String[] args) {
        String s = SM2Util.decryptData("442024eb61ff92a4119c53ca24b0f8d07ab738706010ee69cc70b95df6a67472", "044b68c5fdc53fbbacdee4653127a592bec8dc05fa7d03e99418ef46e2e7b7e1964852775c3c24c6f50ab90515c0d89e6c436425dcb0dd28d12d6fc4cb97ebd5672c8c745b5e12698d7128310970f7784d0c09f7b8c95f5ae1f32a8cddd0bd5f99534844cbaa21b9ab37aa54e388fe2a0d03ff");
        System.out.println(s);

    }

}
