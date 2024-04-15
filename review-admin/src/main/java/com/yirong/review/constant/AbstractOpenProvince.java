package com.yirong.review.constant;

import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.service.AbstractAdminService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * @author hmq
 * @Company 福建亿榕信息技术有限公司
 * @since 2022/4/1
 */
@Slf4j
@Component
public class AbstractOpenProvince {

    @Value("${csp.file-server.open-province:false}")
    private Boolean openProvince;

    @Autowired
    private AbstractAdminService adminService;

    /**
     * 根据是否开启省网获取请求参数
     * @param user
     * @return
     */
    public Map<String,Object> getParamMap(User user){
        Map<String,Object> map = new HashMap<>();
        if(openProvince){
            if(user == null){
                return map;
            }
            user = adminService.findByUserName(user.getUserName());
            log.info("根据省网获取信息省网ID" + user.getProvince());
            map.put("province",user.getProvince());
        }
        return map;
    }

    /**
     * 根据是否开启省网获取请求参数
     * @param request
     * @return
     */
    public Map<String,Object> getParamMap(HttpServletRequest request){
        Map<String,Object> map = new HashMap<>();
        if(openProvince){
            log.info("xfile已开启根据省网区分配置");
            String username = request.getHeader("x-user-header");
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
            }
            map.put("province",user.getProvince());
        }
        return map;

    }

}
