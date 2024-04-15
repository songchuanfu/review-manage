package com.yirong.review.domain.enumration;

import java.util.Arrays;
import java.util.Objects;

/**
 * @description: 日志状态的枚举类
 * @author:gaorenyao
 * @createTime:2021/8/26 10:08
 * @version:1.0
 */
public enum OauthValidStatusEnum {

    SUCCESS(0,"获取token成功"),
    FAILE(1,"获取token失败");

    private int code;

    private String msg;

    OauthValidStatusEnum(int code, String msg){
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }


    public static OauthValidStatusEnum getByCode(int code) {
        return Arrays.stream(values()).filter(e -> Objects.equals(code, e.code)).findFirst().orElse(FAILE);
    }
}
