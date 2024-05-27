package com.yirong.review.controller;/*
package com.yirong.review.controller;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yirong.csp.auth.client.token.IscAuthenticationToken;
import com.yirong.csp.auth.server.core.CoreAuthService;
import com.yirong.csp.auth.server.service.ITokensService;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.pwdEncoder.SMUtilService;
import com.yirong.csp.common.service.AbstractAdminService;
import com.yirong.csp.common.utils.AesUtil;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.common.utils.encrypt.SM2Util;
import com.yirong.csp.common.vo.Result;
import com.yirong.csp.medium.auth.entity.MediassetEntity;
import com.yirong.csp.medium.auth.service.IMediassetService;
import com.yirong.review.util.SetCookieUtil;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Set;

@Api("总部免密登录接口")
@RestController
@Slf4j
public class HeadquartersLoginController {

    */
/**
     * 放入redis的key
     *//*

    private final static String KEY = "headquartersUserKey";
    @Value("${csp.sm.sm2PrivateKey}")
    private String sm2PrivateKey;
    @Autowired
    private IMediassetService mediassetService;
    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private AbstractAdminService adminService;
    @Autowired
    private CoreAuthService coreAuthService;
    @Autowired
    private ITokensService tokensService;

    @Autowired
    private SMUtilService passwordEncoder;
    @PostMapping({"/headLogin"})
    public Result headLogin(HttpServletRequest request, HttpServletResponse response, String token, String nonce, String timestamp, String signature) {
        if (StringUtils.isEmpty(token) || StringUtils.isEmpty(nonce) || StringUtils.isEmpty(timestamp) || StringUtils.isEmpty(signature)) {
            return Result.failed("相关参数不能为空");
        }
        String sign = "nonce={nonce}&timestamp={timestamp}&token={token}";
        sign = sign.replace("{nonce}", nonce).replace("{timestamp}", timestamp).replace("{token}", token);
        log.info("拼接参数：{}", sign);
        String sha1Sign = DigestUtils.sha1Hex(sign);
        */
/**
         * 备注：如果现场出现该情况：log只打印到下面这一行log.info()，且无报错，接口无返回值，code:200。
         *      则先排查NTP时间是否同步！有现场出现NTP慢3分钟-导致该异常情况！
         *//*

        log.info("服务端签名加密串：{}", sha1Sign);
        if (!signature.equalsIgnoreCase(sha1Sign)) {
            return Result.failed("签名参数不一致");
        }
        //时间比较，时间参数为当前时间5分钟内
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime lo1 = LocalDateTime.parse(timestamp, df);
        LocalDateTime lo2 = LocalDateTime.now();
        long val = lo1.until(lo2, ChronoUnit.MINUTES);
        if (!(val >= 0 && val <= 5)) {
            return Result.failed("请求超时");
        }
        log.info("start 获取解密密钥");
        //使用sm2解密，获取解密密钥
        MediassetEntity media = mediassetService.getOne(new QueryWrapper<>());
        if (media == null || StringUtils.isEmpty(media.getMediaClientsecret())) {
            return Result.failed("未配置密钥");
        }
        String secret = SM2Util.decryptData(sm2PrivateKey, media.getMediaClientsecret());
        String userToke;
        log.info("success 获取解密密钥：{}", secret);
        try {
            byte[] s = Base64.getDecoder().decode(token);
            userToke = AesUtil.decryptData(new String(s), secret);
            log.info("成功 userToke：{}", userToke);
        } catch (Exception e) {
            log.error("token参数解密失败", e);
            return Result.failed("token解密失败");
        }
        //判断token是否是唯一的
        Set<String> set = redisTemplate.boundSetOps(KEY).members();
        if (set.contains(userToke)) {
            return Result.failed("token为重复请求");
        }
        String userName = userToke.split("\\|")[0];
        User user = adminService.selectByUserName(userName);
        if (user == null) {
            return Result.failed("用户不存在");
        }
        IscAuthenticationToken iscToken = new IscAuthenticationToken(user.getUserName());
        OAuth2AccessToken accessToken = this.coreAuthService.createUserToken(request, iscToken, "customer");
        String jsonStr = JSONUtil.parse(user).toString();
        this.tokensService.putIscUserBeanByToken(accessToken.getValue(), jsonStr);
        log.info("用户[{}]，登录成功!", user.getUserName());

        String userAgentStr = request.getHeader("User-Agent");
        Cookie cookie = SetCookieUtil.getCookie(userAgentStr,accessToken,passwordEncoder);
        response.addCookie(cookie);

        return Result.succeed(accessToken);
    }
}
*/
