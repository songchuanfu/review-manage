package com.yirong.review.util;

import com.aostarit.smcrypto.CipherMode;
import com.aostarit.smcrypto.Sm2Utils;
import com.aostarit.smcrypto.Sm3Utils;
import com.aostarit.smcrypto.Sm4Utils;
import com.yirong.csp.common.pwdEncoder.SMUtilService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.common.OAuth2AccessToken;

import javax.servlet.http.Cookie;
import java.security.SecureRandom;
import java.util.Random;
@Slf4j
public class SetCookieUtil {

    public static Cookie getCookie(String userAgentStr, OAuth2AccessToken accessToken,SMUtilService passwordEncoder){
        String cookiePrm = "ceParm";
        String parm = passwordEncoder.sm4Encrypt(userAgentStr+"|"+accessToken.getValue());
        Cookie cookie = new Cookie(cookiePrm, parm);
        cookie.setPath("/");
        //cookie.setHttpOnly(true);
       // System.out.println(accessToken.getExpiresIn());
        cookie.setMaxAge(accessToken.getExpiresIn());
        return cookie;
    }
}
