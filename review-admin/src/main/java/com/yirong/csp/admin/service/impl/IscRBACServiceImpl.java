package com.yirong.csp.admin.service.impl;/*
package com.yirong.csp.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.yirong.csp.admin.service.*;
import com.yirong.csp.admin.utils.IscDataToBizDataUtil;
import com.yirong.csp.admin.vo.OrgCompanyVo;
import com.yirong.csp.common.entity.*;
import com.yirong.csp.common.exception.CspException;
import com.yirong.csp.common.exception.CspLoginException;
import com.yirong.csp.common.pwdEncoder.SMUtilService;
import com.yirong.csp.common.service.IResourceService;
import com.yirong.csp.common.service.IUserService;
import com.yirong.csp.common.service.SecurityService;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.sm.contants.CspIscConstants;
import com.yirong.csp.sm.dto.*;
import com.yirong.csp.sm.properties.IscProperties;
import com.yirong.csp.sm.service.IscApiService;
import com.yirong.csp.sm.service.adapter.helper.IOrganizationService;
import com.yirong.csp.sm.util.IscUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.stream.Collectors;

*/
/**
 * @author liyueken
 * @title: CspRBACServiceImpl
 * @description: isc混合模式：当本地擦不到数据时，从isc获取，并且入库本地csp数据库中，下次访问直接从数据库中获取，
 * 本地存在用户、组织、角色、相关表数据（资源数据不存在），但是不进行页面上的维护，只是存储在数据库中便于系统连表关联查询
 * 当resourceType=0时，资源是本地维护，当resourceType=1时，资源是isc维护，
 * @date 2021/9/1 16:51
 *//*

@Slf4j
@Service("iscRBACServiceImpl")
@ConditionalOnExpression("'${csp.isc.isEnableIsc}'.equals('true') && '${csp.isc.implType}'.equals('1')")
public class IscRBACServiceImpl implements IRBACService {

    @Autowired
    private IscApiService iscApiService;

    @Autowired
    private IscProperties iscProperties;

    @Autowired
    private IUserService userService;

    @Autowired
    private SMUtilService passwordEncoder;

    //这个是isc的组织
    @Autowired
    private IOrgnizationService orgnizationService;

    @Autowired
    private IOrganizationService iscOrganizationService;

    @Autowired
    private IRoleService roleService;

    @Autowired
    private IscInitService iscInitService;

    @Autowired
    private IUserRoleService userRoleService;

    @Autowired
    private IOrgUserService orgUserService;

    @Autowired
    private IscUtil iscUtil;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private SecurityService securityService;

    @PostConstruct
    public void init(){
        log.info("当前系统生效的【IRBACService】实现类是：{},isc配置如下：{}",this.getClass().toString(), JSONUtil.formatJsonStr(JSONUtil.toJsonStr(this.iscProperties)));
    }

    //
    @Override
    public LoginAppUser findByUserName(String userName) {
        //这里直接去数据库获取，如果是空的，user会返回null。数据库没有则去isc获取；然后将数据同步至数据库，返回封装的LoginAppUser对象；
        LoginAppUser loginAppUser = userService.findByUserName(userName);
        if (loginAppUser != null) {
            return loginAppUser;
        }
        //去isc获取
        IscUserDTO iscUserDTO = iscApiService.getUserByUserName(userName);
        if (iscUserDTO == null) {
            return null;
        }
        //插入数据库；返回包装后的user对象，用户缓存信息存放；【这个方法没有获取资源的api调用】
        User user = insertDb(iscUserDTO);
        //添加资源信息
        return getCurrentUserResFromDB(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User selectByUserName(String userName) {
        User dbUser = userService.selectByUserName(userName);
        if (dbUser != null) {
            return dbUser;
        }
//        实时去isc获取
        IscUserDTO iscUserDTO = iscApiService.getUserByUserName(userName);

        User user = this.toUser(iscUserDTO);
        OrgDTO orgsByUserId = iscApiService.getBusiOrgsByUserId(iscUserDTO.getId(), iscProperties.getAppid());
        if (orgsByUserId != null) {
            user.setOrgId(orgsByUserId.getId());
            user.setOrgName(orgsByUserId.getName());
        }
        return user;
    }

    //获取当前登陆用户的资源信息。改方法只有当用户登陆时，并且不存在于数据库中，才会被调用；
    public LoginAppUser getCurrentUserResFromDB(User user){
        if (user == null) {
            return null;
        }
        //资源如果从csp获取，直接调用csp底层；
        if (iscProperties.getResourceType().equals("0")) {
            LoginAppUser currentAppUser = userService.getCurrentAppUser(user, true);
            return currentAppUser;
        }
        LoginAppUser loginAppUser = new LoginAppUser();

        BeanUtils.copyProperties(user, loginAppUser);
        //角色信息
        //isc资源信息
        List<MenuDTO> menuDTOS = iscApiService.getFuncTreeByUserId(user.getId(), iscProperties.getAppid());
        List<Resource> menus = IscDataToBizDataUtil.menuDtoToRes(menuDTOS);

        loginAppUser.setResList(menus);
        Set<String> setRes = menus.stream().map(Resource::getPath).collect(Collectors.toSet());
        loginAppUser.setPermissions(setRes);

        loginAppUser.setIsNeedChangePwd(false);

        //本地获取组织信息，因为之前已经入库了
        setUserOrgInfo(loginAppUser, user.getId());
        return loginAppUser;
    }


    //这个方法页面登陆成功后，会获取当前登陆用户的信息给到前端；直接从缓存中获取即可；
    @Override
    public LoginAppUser getCurrentUser() {
        //资源从缓存中获取，updateTime:2022.05.31
        LoginAppUser result = securityService.getCurrentUser();
        //敏感信息不暴露
        result.setPassword(null);
        result.setHistoryPwd(null);
        result.setResetPwd(null);
        result.setPasswordBak(null);
        result.setPasswordCode(null);
        result.setIdcardNoCode(null);
        result.setMobileCode(null);
        //禅道BUG256--邮箱需加密返回。
//        if(StrUtil.isNotBlank(result.getEmail())) {
//            result.setEmail(passwordEncoder.sm2Encrypt(result.getEmail()));
//        }

        // 电话号，身份证号和邮箱读取时进行国密4解密，再进行国密2(B)加密
        if (!StringUtils.isBlank(result.getMobile())) {
            result.setMobile(passwordEncoder.mobileDecrypt(result.getMobile(), result));
        }

        if (!StringUtils.isBlank(result.getIdcardNo())) {
            result.setIdcardNo(passwordEncoder.idCardNoDecrypt(result.getIdcardNo(), result));
        }

        if (!StringUtils.isBlank(result.getEmail())) {
            result.setEmail(passwordEncoder.emailDecrypt(result.getEmail(), result));
        }
        return result;
    }

    private void setUserOrgInfo(LoginAppUser loginAppUser, String id) {
        //查询用户机构关联表
        Map<String,Object> map = orgnizationService.getOrgAndCompanyInfo(id);
        if (map != null) {
            OrgCompanyVo orgCompanyVo = BeanUtil.mapToBean(map, OrgCompanyVo.class, true);
            BeanUtils.copyProperties(orgCompanyVo, loginAppUser);
        }
    }

    @Override
    public User getFullUserByUserName(String userName) {
        User fullUserByUserName = userService.getFullUserByUserName(userName);
        if (fullUserByUserName != null) {
            return fullUserByUserName;
        }
        //用户基础信息
        IscUserDTO userDto = iscApiService.getUserByUserName(userName);
        if (null == userDto) {
            return null;
        }
        //包含组织信息
        User user = this.toUser(userDto);
        //资源信息
//        List<MenuDTO> menuDTOS = iscApiService.getFuncTreeByUserId(userDto.getId(), iscProperties.getAppid());
//        List<Resource> menus = IscDataToBizDataUtil.menuDtoToRes(menuDTOS);
//        List<Resource> destResources = new ArrayList<>();
//        IscDataToBizDataUtil.getAllResources(menus, destResources);
//        loginAppUser.setResList(destResources);
//        Set<String> setRes = destResources.stream().map(Resource::getPath).collect(Collectors.toSet());
//        loginAppUser.setPermissions(setRes);
        //角色信息
        List<Role> roles = getRoles(userDto.getId());
        user.setRoles(roles);
        return user;
    }

    private List<Role> getRoles(String userIid) {
        List<RoleDTO> iscRoleDtos = iscApiService.getRolesByUserId(userIid, iscProperties.getAppid());
        List<Role> roles = new ArrayList<>();
        if (!CollectionUtils.isEmpty(iscRoleDtos)) {
            for (RoleDTO iscRole : iscRoleDtos) {
                Role role = new Role();
                role.setId(iscRole.getId());
                role.setRoleName(iscRole.getRoleName());
                role.setRoleCode(StringUtils.isBlank(iscRole.getRoleCode()) ? "" : iscRole.getRoleCode());
                role.setRoleType(iscUtil.parseIscRoleTypeToCsp(iscRole.getRoleCode()));
                role.setIsSys(iscUtil.parseIscRoleIsSysToCsp(iscRole.getRoleCode()));
                role.setIsAdmin(iscUtil.parseIscRoleIsAdminToCsp(iscRole.getRoleCode()));
                roles.add(role);
            }
        } else {
            //TODO:随便创建一个
            Role role = new Role();
            role.setId("111111111");
            role.setRoleName("查询isc角色找不到");
            role.setRoleCode("default");
            role.setRoleType("default");
            roles.add(role);
        }
        return roles;
    }

    private User insertDb(IscUserDTO iscUserDTO) {
        //组织属性
        List<OrganizationNatureDto> orgPropertyList = new ArrayList<>();
        try {
            orgPropertyList = iscApiService.getOrgProperty(iscProperties.getAppid(), null);
        } catch (Exception e) {
            log.error("获取组织属性失败:" + e.getMessage());
            e.printStackTrace();
        }
        Map<String, OrganizationNatureDto> orgPropertyMap = new HashMap();
        if (!CollectionUtils.isEmpty(orgPropertyList)) {
            for (OrganizationNatureDto organizationNature : orgPropertyList) {
                orgPropertyMap.put(organizationNature.getId(), organizationNature);
            }
        }
        //组织
        OrgDTO orgDTO = iscApiService.getBusiOrgsByUserId(iscUserDTO.getId(), iscProperties.getAppid());
        if (orgDTO == null) {
            throw new CspLoginException("用户 " + iscUserDTO.getId() + " 没有绑定业务组织");
        }
        Orgnization orgnization = orgnizationService.getById(orgDTO.getId());
        if (orgnization == null) {
            orgnization = new Orgnization();
            BeanUtil.copyProperties(orgDTO, orgnization);
            orgnization.setIsUpdate(false);//需要一个标识为了兼容
            orgnization.setType(1);//默认都是单位，除了以下下情况
            if (StringUtils.isNoneBlank(orgDTO.getIscOrgNatureId())) {
                if (orgPropertyMap.size() > 0) {
                    if (!"单位".equals(orgPropertyMap.get(orgDTO.getIscOrgNatureId()).getName())) {
                        orgnization.setType(2);
                    }
                }
            }
            orgnizationService.saveOrUpdateOrg(orgnization);
        }
        List<UserRole> userRoles = new ArrayList<>();
        List<Role> cspRoles = new ArrayList<>();
        //角色(包含组织信息)
        List<RoleDTO> roleList = iscApiService.getRolesByUserId(iscUserDTO.getId(), iscProperties.getAppid());
        if (!CollectionUtils.isEmpty(roleList)) {
            for (RoleDTO roleDTO : roleList) {
                Role role = new Role();
                BeanUtil.copyProperties(roleDTO, role);
                role.setRoleName(roleDTO.getRoleName());
                role.setCompanyId(orgDTO.getId());
                role.setCompanyCode(orgDTO.getCompanyCode());
                role.setCompanyName(orgDTO.getCompanyName());
                role.setRoleCode(roleDTO.getRoleCode());
                role.setRoleType(iscUtil.parseIscRoleTypeToCsp(roleDTO.getRoleCode()));
                role.setIsAdmin(iscUtil.parseIscRoleIsAdminToCsp(roleDTO.getRoleCode()));
                role.setIsSys(iscUtil.parseIscRoleIsSysToCsp(roleDTO.getRoleCode()));
                cspRoles.add(role);
                roleService.saveOrUpdate(role);

                //用户角色
                UserRole userRole = new UserRole();
                userRole.setUserId(iscUserDTO.getId());
                userRole.setRoleId(roleDTO.getId());
                userRoles.add(userRole);

            }

        }else {
            log.error("配置信息不完整，请检查：该角色下查询步到角色信息；");
            throw new CspException("配置信息不完整，请检查");
        }

        //用户角色插入
        userRoleService.deleteUserRole(iscUserDTO.getId(), null);
        userRoleService.saveOrUpdateBatch(userRoles);

        //组织用户
        OrgUser orgUser = new OrgUser();
        orgUser.setOrgId(orgDTO.getId());
        orgUser.setUserId(iscUserDTO.getId());
        orgUserService.deleteOrgUser(iscUserDTO.getId(), null);
        orgUserService.saveOrUpdate(orgUser);

        //新增/修改用户
        User userInfo = this.toUser(iscUserDTO);
        //需要新增csp_sys_org_user
        userInfo.setOrgId(orgDTO.getId());
        //需要新增csp_sys_user_role
        String roleIds = roleList.stream().map(s -> s.getId()).collect(Collectors.joining(","));
        userInfo.setRoleId(roleIds);
        userService.saveOrUpdateUser(userInfo);
        //角色绑定资源,如果是本地管理资源，需要初始化入库；
        if (!CollectionUtils.isEmpty(cspRoles)) {
            if (iscProperties.getResourceType().equals("0")) {
                iscInitService.initRoleRes(cspRoles);
            }
        }
        userInfo.setRoles(cspRoles);
        return userInfo;
    }

    private User toUser(IscUserDTO iscUserDTO) {
        if (StringUtils.isNotBlank(iscUserDTO.getEmail())) {
            iscUserDTO.setEmail(passwordEncoder.sm2Encrypt(iscUserDTO.getEmail()));
        }
        if (StringUtils.isNotBlank(iscUserDTO.getMobile())) {
            iscUserDTO.setMobile(passwordEncoder.sm2Encrypt(iscUserDTO.getMobile()));
        }
        User user = new User();
        user.setId(iscUserDTO.getId());
        user.setUserName(iscUserDTO.getUserName());
        user.setFullName(iscUserDTO.getName());
        user.setNickName(iscUserDTO.getName());
        user.setEmail(iscUserDTO.getEmail());
        user.setStatus(Integer.valueOf(iscUserDTO.getState()));
        user.setMobile(iscUserDTO.getMobile());
        if ("1".equals(iscUserDTO.getState())) {
            user.setEnabled(true);
        } else {
            user.setEnabled(false);
        }
        user.setSex("0");
        user.setUserType("1");
        return user;
    }
}
*/
