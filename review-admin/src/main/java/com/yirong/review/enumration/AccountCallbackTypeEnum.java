package com.yirong.review.enumration;

import java.util.Arrays;
import java.util.Objects;

/**
 * @description: 账号回调的类型
 * @author:gaorenyao
 * @createTime:2021/8/24 14:02
 * @version:1.0
 */
public enum AccountCallbackTypeEnum {

    NOT_CALLBACK(0,"无需回调"),
    AUTOMATIC_CALLBACK(1,"自动回调"),
    MANUAL_CALLBACK(2,"手工回调");

    private int code;

    private String msg;

    AccountCallbackTypeEnum(int code,String msg){
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public static AccountCallbackTypeEnum getByCode(int code) {
        return Arrays.stream(values()).filter(e -> Objects.equals(code, e.code)).findFirst().orElse(NOT_CALLBACK);
    }
}
