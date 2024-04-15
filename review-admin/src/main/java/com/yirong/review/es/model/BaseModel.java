package com.yirong.review.es.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.utils.DateUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.Serializable;
import java.text.ParseException;
import java.util.Date;
import java.util.List;

/**
 * @author cyf
 * @Company 福建亿榕信息技术有限公司
 * @date 2019/10/25 9:05
 * @description 查询条件基础类
 * @modified
 */
@Getter
@Setter
@Slf4j
public class BaseModel implements Serializable {

    private static final String DATE_FORMAT = "yyyy-MM-dd";
    private static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    private static final long serialVersionUID = -5003646075135490661L;

    /**
     * 开始时间-结束时间
     */
    @ApiModelProperty(value = "开始时间-结束时间", dataType = "List",example = "[\"yyyy-MM-dd HH:mm:ss\"]")
    private List<String> startToEnd;

    /**
     * 开始时间
     */
    @JsonIgnore
    private Date startTime;

    /**
     * 结束时间
     */
    @JsonIgnore
    private Date endTime;

    /**
     * 当前页码
     */
    @ApiModelProperty(value = "当前页码", dataType = "Integer")
    private Integer page;

    /**
     * 查询条数
     */
    @ApiModelProperty(value = "查询条数", dataType = "Integer")
    private Integer limit;

    /**
     * 状态：0不可用 1可用
     */
    @ApiModelProperty(value = "状态: 0不可用 1可用", dataType = "Integer")
    private Integer status;

    /**
     * 当前登录用户信息
     */
    @JsonIgnore
    private User user;
    /**
     * 当前登录的用户名
     */
    @JsonIgnore
    private String userName;

    /**
     * 当前用户机构号
     */
    @JsonIgnore
    private String orgId;

    /**
     * 当前用户机构名称
     */
    @JsonIgnore
    private String orgName;


    public Integer getPage() {
        return page == null ? 1 : page;
    }

    public Integer getLimit() {
        return limit == null ? 10 : limit;
    }

    public Date getStartTime() {
        if(startToEnd != null && startToEnd.size() > 0){
            try {
            	String sdateTime=startToEnd.get(0).trim();
            	if (sdateTime.length()==16) {
            		sdateTime=sdateTime+":00";
            	}
                startTime = DateUtils.parseDate(sdateTime,new String[]{DATE_TIME_FORMAT,DATE_FORMAT});
            } catch (ParseException e) {
                log.error("异常",e);
            }
        }
        return startTime;
    }

    public Date getEndTime() {
        if(startToEnd != null && startToEnd.size() > 1){
            try {
            	String edateTime=startToEnd.get(1).trim();
            	if (edateTime.length()==16) {
            		edateTime=edateTime+":00";
            	}
                endTime = DateUtils.parseDate(edateTime,new String[]{DATE_TIME_FORMAT,DATE_FORMAT});
            } catch (ParseException e) {
                log.error("异常",e);
            }
        }
        return endTime;
    }

    public User getUser() {
        if(user == null){
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && !(authentication instanceof AnonymousAuthenticationToken)) {
                user = (User)authentication.getPrincipal();
            }
        }
        return user;
    }

    public String getUserName() {
        if(getUser() != null){
            userName = user.getUserName();
        }
        return userName;
    }

    public String getOrgId() {
        if(getUser() != null){
            orgId = user.getOrgId();
        }
        return orgId;
    }

    public String getOrgName() {
        if(getUser() != null){
            orgName = user.getOrgName();
        }
        return orgName;
    }
}
