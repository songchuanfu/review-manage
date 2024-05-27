package com.yirong.csp.admin.service.impl;/*
package com.yirong.csp.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestAlgorithm;
import cn.hutool.crypto.digest.Digester;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.admin.dao.RoleResDao;
import com.yirong.csp.admin.dao.UserDao;
import com.yirong.csp.admin.service.*;
import com.yirong.csp.admin.utils.IscDataToBizDataUtil;
import com.yirong.csp.admin.utils.ResUtil;
import com.yirong.csp.admin.vo.OrgCompanyVo;
import com.yirong.csp.admin.vo.ResourceVo;
import com.yirong.csp.common.annotation.CspOperLog;
import com.yirong.csp.common.constant.CommonConstant;
import com.yirong.csp.common.constant.SecurityConstants;
import com.yirong.csp.common.constant.SysParamConstant;
import com.yirong.csp.common.entity.*;
import com.yirong.csp.common.enumeration.CodeEnum;
import com.yirong.csp.common.enumeration.EventTypeEnum;
import com.yirong.csp.common.enumeration.OperEventEnum;
import com.yirong.csp.common.enumeration.UserStatusEnum;
import com.yirong.csp.common.exception.ReturnFrontException;
import com.yirong.csp.common.properties.ServerProperties;
import com.yirong.csp.common.pwdEncoder.SMUtilService;
import com.yirong.csp.common.service.IResourceService;
import com.yirong.csp.common.service.IUserService;
import com.yirong.csp.common.service.SecurityService;
import com.yirong.csp.common.service.impl.BaseServiceImpl;
import com.yirong.csp.common.sign.SignUtil;
import com.yirong.csp.common.utils.StringUtils;
import com.yirong.csp.common.utils.VerifyUtil;
import com.yirong.csp.common.utils.time.ClockUtil;
import com.yirong.csp.common.utils.time.DateUtil;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.csp.common.vo.user.User2Vo;
import com.yirong.csp.common.vo.user.UserRoleDto;
import com.yirong.csp.common.vo.user.UserVo;
import com.yirong.csp.sm.dto.MenuDTO;
import com.yirong.csp.sm.properties.IscProperties;
import com.yirong.csp.sm.service.IscApiService;
import com.yirong.csp.starter.redis.lock.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service(value = "userServiceImpl")
public class UserServiceImpl extends BaseServiceImpl<UserDao, User> implements IUserService {
    private final static String LOCK_KEY_USERNAME = CommonConstant.LOCK_KEY_PREFIX + "username:";

    private static final String ADMIN_PHONE_EXIT_MSG = "手机号已存在";

    @Autowired
    private SMUtilService passwordEncoder;

    @Autowired
    private UserDao userDao;
    @Autowired
    private IUserRoleService userRoleService;
    @Autowired
    private IOrgUserService orgUserService;

    @Autowired
    private IOrgnizationService orgnizationService;

    @Autowired
    private RoleResDao roleResDao;

    @Autowired
    private DistributedLock lock;

    @Autowired
    private IParamService paramService;

    @Autowired
    private IScheduleService schedulesService;

    @Autowired
    private AdminMultipleService adminMultipleService;

    @Autowired
    private ServerProperties serverProperties;

    //GAP数据同步
    @Autowired
    private GapSynIntService gapSynIntService;

    @Value("${csp.engine.enable:false}")
    private Boolean enable;

    @Value("${csp.isc.isEnableIsc:false}")
    private Boolean isEnableIsc;

    @Autowired
    private HttpServletRequest request;

    @Autowired
    private IResourceService resSerivce;

    @Autowired
    private SecurityService securityService;

    @Autowired
    private IscProperties iscProperties;

    @Autowired
    private IscApiService iscApiService;
    */
/**
     * 新增
     *
     * @param user
     * @return
     *//*

    @CspOperLog(description = "用户管理-新增用户信息", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.ADD)
    public Result saveUser(User user) {
        return this.saveOrUpdateUser(user);
    }

    */
/**
     * 新增
     *
     * @param user
     * @return
     *//*

    @CspOperLog(description = "用户管理-修改用户信息", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.EDITOR)
    public Result updateUser(User user) {
        return this.saveOrUpdateUser(user);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result saveOrUpdateUser(User user) {
        //新增用户
        String sendMailPwd = "";
        if (user.getId() == null || "".equals(user.getId())) {
            user.setEnabled(Boolean.TRUE);
            if (StrUtil.isBlank(user.getPassword())) {
                //获取密码（随机密码或默认密码，默认随机）
                String[] resetPwds = adminMultipleService.getAddUserPasswordAndEncode();
                if (null != resetPwds && resetPwds.length == 2) {
                    String newPassword = resetPwds[1];
                    user.setPassword(newPassword);
                    user.setResetPwd(newPassword);
                    sendMailPwd = resetPwds[0];//明文密码，通过邮箱发送

                    //新增密码备份和密码唯一编码字段，安全3级要求，密码数据完整性和可恢复
                    user.setPasswordBak(newPassword);
                    if (StrUtil.isNotBlank(newPassword)) {
                        String passwordCode = SignUtil.getPwdSign(newPassword);
                        user.setPasswordCode(passwordCode);
                    }
                }
            }
        }
        // 电话号，身份证号和邮箱存储的是sm4密文
        // 手机号验证
        if (!StringUtils.isBlank(user.getMobile())) {
            Result checkMobileRs = adminMultipleService.checkMobile(user.getMobile());
            if (checkMobileRs.getCode() == CodeEnum.SUCCESS.getCode()) {
                String mobile = passwordEncoder.sm2Decrypt(user.getMobile());
                Digester md5 = new Digester(DigestAlgorithm.MD5);
                String mobileCode = md5.digestHex(mobile);
                user.setMobileCode(mobileCode);
                String sm4Mobile = passwordEncoder.sm4Encrypt(mobile);
                if (sm4Mobile == null) Result.failed("操作失败");
                user.setMobile(sm4Mobile);
            } else {
                return checkMobileRs;
            }
        } else {
            user.setMobile(null);
        }
        // 身份证号验证
        if (!StringUtils.isBlank(user.getIdcardNo())) {
            Result checkIdCardRs = adminMultipleService.checkIdCard(user.getIdcardNo());
            if (checkIdCardRs.getCode() == CodeEnum.SUCCESS.getCode()) {
                String idCardNo = passwordEncoder.sm2Decrypt(user.getIdcardNo());
                Digester md5 = new Digester(DigestAlgorithm.MD5);
                String IdCardNoCode = md5.digestHex(idCardNo);
                user.setIdcardNoCode(IdCardNoCode);
                String sm4IdCardNo = passwordEncoder.sm4Encrypt(idCardNo);
                if (sm4IdCardNo == null) Result.failed("操作失败");
                user.setIdcardNo(sm4IdCardNo);
            } else {
                return checkIdCardRs;
            }
        } else {
            user.setIdcardNo(null);
        }
        if (!StringUtils.isBlank(user.getEmail())) {
            String email = passwordEncoder.sm2Decrypt(user.getEmail());
            String sm4Email = passwordEncoder.sm4Encrypt(email);
            if (sm4Email == null) Result.failed("操作失败");
            user.setEmail(sm4Email);
        } else {
            user.setEmail(null);
        }

        String username = user.getUserName();

        boolean result = super.saveOrUpdateIdempotency(user, lock
                , LOCK_KEY_USERNAME + username, new QueryWrapper<User>().eq("user_name", username)
                , username + "已存在");

        //更新机构
        if (result && StrUtil.isNotEmpty(user.getOrgId())) {
            orgUserService.deleteOrgUser(user.getId(), null);
            orgUserService.save(new OrgUser(user.getOrgId(), user.getId()));
        }
        String auditMsg = null;
        //更新角色
        if (result && StrUtil.isNotEmpty(user.getRoleId())) {
            List<String> roleIds = Arrays.asList(user.getRoleId().split(","));
            List<Role> userRole = userRoleService.findRolesByUserId(user.getId(), null);
            List<String> dbRoleIds = new ArrayList<String>();
            Boolean isSame = true;
            if (CollectionUtil.isNotEmpty(userRole)) {
                for (Role role : userRole) {
                    dbRoleIds.add(role.getId());
                }
                isSame = this.checkDiffrent(roleIds, dbRoleIds);
            }
            //修改了角色分配
            if (!isSame) {
                //添加一条审核记录
                Schedule schedule = new Schedule();
                JSONObject json = new JSONObject();
                //修改账号角色变更审核
                schedule.setType(CommonConstant.AUDIT_USER_ROLE_CHANGE);
                schedule.setName("修改用户[" + user.getUserName() + "]进行角色变更");
                json.put("id", user.getId());
                json.put("roleId", user.getRoleId());
                schedule.setContent(JSONObject.toJSONString(json));
                schedule.setCreateTime(new Date());
                User loginUser = securityService.getLoginUser(request, false);
                schedule.setCreator(loginUser.getId());
                schedule.setObjectId(user.getId());
                schedulesService.save(schedule);
                auditMsg = "处理成功，等待审核后方能生效";
            } else {
                userRoleService.deleteUserRole(user.getId(), null);
                if (!CollectionUtils.isEmpty(roleIds)) {
                    List<UserRole> roleUsers = new ArrayList<>(roleIds.size());
                    roleIds.forEach(roleId -> roleUsers.add(new UserRole(user.getId(), roleId.toString())));
                    userRoleService.saveBatch(roleUsers);
                }
            }
        }

        //开启同步流程引擎
        if (enable) {
            Integer userStatus = user.getStatus();
            if (null == userStatus) {
                //更新
                if (StrUtil.isNotBlank(user.getId())) {
                    User dbUser = this.baseMapper.selectById(user.getId());
                    if (null != dbUser) {
                        userStatus = dbUser.getStatus();
                    }
                }
            }
            //状态是已激活的，才需要同步用户信息。
            if (null != userStatus && userStatus == UserStatusEnum.ACTIVE.getCode()) {
                //新增记录到GAP系统同步接口表(开启流程引擎集成时才会写入表)
                gapSynIntService.saveSynInt(user.getId(), user.getUserName(), gapSynIntService.getTYPE_USER(), gapSynIntService.getOP_TYPE_SAVE_UPDATE());
            }
        }

        if (StrUtil.isNotBlank(sendMailPwd)) {
            adminMultipleService.sendPwdMail(user.getUserName(), sendMailPwd, "新增用户密码信息");
        }
        String msg = StrUtil.isNotBlank(auditMsg) ? auditMsg : "操作成功";
        return result ? Result.succeed(user, msg) : Result.failed("操作失败");
    }


    @Override
    public LoginAppUser findByUserName(String userName) {
        User user = this.selectByUserName(userName);
        return getLoginAppUser(user);
    }

    @Override
    public LoginAppUser findByOpenId(String openId) {
        User user = this.selectByOpenId(openId);
        return getLoginAppUser(user);
    }

    @Override
    public LoginAppUser findByMobile(String mobile) {
        User user = this.selectByMobile(mobile);
        return getLoginAppUser(user);
    }

    private LoginAppUser getLoginAppUser(User user) {
        return getCurrentAppUser(user, true);
    }


    @Override
    public LoginAppUser getCurrentAppUser(User user, Boolean isLoadRes) {
        if (user != null) {
            LoginAppUser loginAppUser = new LoginAppUser();
            BeanUtils.copyProperties(user, loginAppUser);

            //开启ISC集成，登录无需验证密码
            if(!isEnableIsc) {
            	Integer effecDay = 0;
                String pwdEffectiveDay = paramService.getValueByParamKey(SysParamConstant.USER_CSPPASS_EXPIRED_TIME);
                if (pwdEffectiveDay != null) {
                    effecDay = Integer.parseInt(pwdEffectiveDay);
                }
                //需要修改密码
                if (StrUtil.isBlank(loginAppUser.getHistoryPwd()) || user.getPwdUpdateTime() == null) {
                    //最后修改时间加系统配置的过期天数
                    loginAppUser.setIsNeedChangePwd(true);
                } else {
                    DateTime expiredTime = cn.hutool.core.date.DateUtil.offsetDay(user.getPwdUpdateTime(), effecDay);
                    if (expiredTime.before(new Date())) {
                        loginAppUser.setIsNeedChangePwd(true);
                    }
                }
            }else {
                //开启isc，都不需要修改密码
                loginAppUser.setIsNeedChangePwd(false);
            }


            //查询用户机构关联表；由获取list的改为获取一个；一个用户只存在于一个组织中；update_by:Can 2022.05.30
            //--------start这里获取部门(基本信息，具体看sql,为了适配原来的逻辑)信息，以及部门所属的单位信息。如果本来就是单位及别，就是获取单位信息。update_by:Can 2022.05.30
            Map<String,Object> map = orgnizationService.getOrgAndCompanyInfo(user.getId());
            if (map != null) {
                OrgCompanyVo orgCompanyVo = BeanUtil.mapToBean(map, OrgCompanyVo.class, true);
                BeanUtils.copyProperties(orgCompanyVo, loginAppUser);
            }
            List<Role> roles = new ArrayList<Role>();
            HttpServletRequest myreq =((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            if("APP".equals(request.getHeader(SecurityConstants.CLIENT_TYPE))) {//移动端
            	roles = userRoleService.findRolesByUserId(user.getId(), 1);
            }else {
            	roles = userRoleService.findRolesByUserId(user.getId(), 0);
            }

            // 设置角色
            loginAppUser.setRoles(roles);

            //资源相关；资源类型；0：本地数据库获取，1：isc服务获取
            if(iscProperties.getIsEnableIsc() && "1".equals(iscProperties.getResourceType())){
                List<MenuDTO> menuDTOS = iscApiService.getFuncTreeByUserId(user.getId(), iscProperties.getAppid());
                List<Resource> menus = IscDataToBizDataUtil.menuDtoToRes(menuDTOS);
                loginAppUser.setResList(menus);
                Set<String> setRes = menus.stream().map(Resource::getPath).collect(Collectors.toSet());
                loginAppUser.setPermissions(setRes);
                loginAppUser.setIsNeedChangePwd(false);
            }else {
                if (!CollectionUtils.isEmpty(roles)) {
                    Set<String> roleIds = roles.parallelStream().map(BaseEntity::getId).collect(Collectors.toSet());
                    //将所有资源都查询出来，而不是只查询type类型为资源的，否则系统中无法获取到所有资源信息；
                    List<Resource> menus = roleResDao.findResourcesByRoleIds(roleIds, null, serverProperties.getType());
                    if (!CollectionUtils.isEmpty(menus)) {
                        Set<String> permissions = menus.parallelStream().map(p -> p.getPath()).collect(Collectors.toSet());
                        // 设置权限集合
                        loginAppUser.setPermissions(permissions);
                        //当前用户无需返回菜单URL，安全要求URL暴露
                        if (isLoadRes) {
                            loginAppUser.setResList(menus);
                        }
                    }
                }
            }
            return loginAppUser;
        }
        return null;
    }

    @Override
    public User selectByUserName(String userName) {
        List<User> users = baseMapper.selectList(
                new QueryWrapper<User>().eq("user_name", userName)
        );
        return getUser(users);
    }

    @Override
    public User selectByMobile(String mobile) {
        List<User> users = baseMapper.selectList(
                new QueryWrapper<User>().eq("mobile", mobile)
        );
        return getUser(users);
    }

    @Override
    public User selectByOpenId(String openId) {
        List<User> users = baseMapper.selectList(
                new QueryWrapper<User>().eq("open_id", openId)
        );
        return getUser(users);
    }

    private User getUser(List<User> users) {
        User user = null;
        if (users != null && !users.isEmpty()) {
            user = users.get(0);
        }
        return user;
    }

    */
/**
     * 给用户设置角色
     *//*

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void setRoleToUser(String id, Set<String> roleIds) {
        User user = baseMapper.selectById(id);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        userRoleService.deleteUserRole(id, null);
        if (!CollectionUtils.isEmpty(roleIds)) {
            List<UserRole> roleUsers = new ArrayList<>(roleIds.size());
            roleIds.forEach(roleId -> roleUsers.add(new UserRole(id, roleId)));
            userRoleService.saveBatch(roleUsers);
        }
    }

    @Transactional
    @Override
    public Result updatePassword(User nuser, String oldPassword, String newPassword) {
        if (oldPassword.equals(newPassword)) {
            return Result.failed("修改的密码不能跟原始密码一致");
        }
        Date date = ClockUtil.currentDate();
        String initPwd = paramService.getValueByParamKey(SysParamConstant.DEF_USER_CSPPASS);

        String id = nuser.getId();
        User sysUser = baseMapper.selectById(id);

        User user = new User();
        user.setId(id);

        if (StrUtil.isNotBlank(oldPassword)) {
            if (!passwordEncoder.matches(oldPassword, sysUser.getPassword())) {
                return Result.failed("旧密码错误");
            }
            oldPassword = passwordEncoder.encode(oldPassword);
        } else {
            oldPassword = sysUser.getPassword();
        }

        String encodePassword = "";
        if (StrUtil.isBlank(newPassword)) {
            newPassword = initPwd;

        } else {
            if (newPassword.toLowerCase().contains(sysUser.getUserName().toLowerCase())) {
                return Result.failed("密码不能包含用户名");
            }
            //修改密码不可以新旧密码一致
            encodePassword = passwordEncoder.encode(newPassword);
            if (encodePassword.equals(initPwd)) {
                return Result.failed("密码不能更改为初始密码");
            } else if (encodePassword.equals(sysUser.getPassword())) {
                return Result.failed("修改的密码不能跟原始密码一致");
            } else {
                newPassword = encodePassword;
            }
        }
        //判断原始的旧密码有几个
        String historyPswData = processHistoryPsw(oldPassword, newPassword, sysUser.getHistoryPwd());

        //存在手机，有可能是首次登录新绑定手机，需要验证
        if (StrUtil.isNotBlank(nuser.getMobile())) {
            String mobile = "";
            //手机号验证
            Result checkMobileRs = adminMultipleService.checkMobile(nuser.getMobile());
            if (checkMobileRs.getCode() == CodeEnum.SUCCESS.getCode()) {
                mobile = checkMobileRs.getData().toString();
            } else {
                return checkMobileRs;
            }

            //手机号和身份证号md5
            Digester md5 = new Digester(DigestAlgorithm.MD5);
            String mobileCode = "";
            if (StrUtil.isNotBlank(mobile)) {
                mobileCode = md5.digestHex(mobile);
                user.setMobileCode(mobileCode);
            }
            //手机号进行了修改
            if (!mobileCode.equals(sysUser.getMobileCode())) {
                //判断手机唯一性
                if (adminMultipleService.isCheckMobile() && this.existMobile(mobileCode)) {
                    return Result.failed(ADMIN_PHONE_EXIT_MSG);
                }
            }
            user.setMobile(nuser.getMobile());
        }


        //修改密码后，重置密码设置为空。错误次数清0
        user.setResetPwd("");
        user.setPwdUpdateTime(new Date());
        user.setOldPassword(oldPassword);
        user.setHistoryPwd(historyPswData);
        user.setPassword(newPassword);
        user.setPwdErrorCount(0);

        //新增密码备份和密码唯一编码字段，安全3级要求，密码数据完整性和可恢复
        user.setPasswordBak(newPassword);
        if (StrUtil.isNotBlank(newPassword)) {
            String passwordCode = SignUtil.getPwdSign(newPassword);
            user.setPasswordCode(passwordCode);
        }

        String expiredTime = paramService.getValueByParamKey(SysParamConstant.USER_CSPPASS_EXPIRED_TIME);
        if (!StringUtils.isEmpty(expiredTime)) {
            //user.setPwdExpiredTime(DateUtil.addMonths(date,Integer.valueOf(expiredTime)));
            //CSP平台的口令有效期是以月为单位，系统参数配置[账号休眠周期（月）]，需要调整成天。
            user.setPwdExpiredTime(DateUtil.addDays(date, Integer.valueOf(expiredTime)));
        }
        baseMapper.updateById(user);
        return Result.succeed("修改成功");
    }

    private String processHistoryPsw(String oldPassword, String newPassword, String dbHistoryPassword) {
        String historyPswData = "";
        List<String> pswList = new ArrayList<>();
        if (StringUtils.isNotEmpty(dbHistoryPassword)) {
            if (dbHistoryPassword.contains(newPassword)) {
                throw new ReturnFrontException("密码不能与历史密码一致");
            }
            //允许保存的历史密码个数

            Integer historyCount = Integer.parseInt(paramService.getValueByParamKey(SysParamConstant.HISTORYPWD_COUNT));
            String[] historyPasswords = dbHistoryPassword.split(",");
            if (historyPasswords.length > 0 && historyPasswords.length >= historyCount) {
                //根据允许的历史密码个数，截取最新的历史密码
                Collections.reverse(Arrays.asList(historyPasswords));
                for (int i = 0; i < historyCount-1; i++) {
                    pswList.add(historyPasswords[i]);
                }
            }else {
                for (int i = 0; i < historyPasswords.length; i++) {
                    pswList.add(historyPasswords[i]);
                }
            }
        }
        pswList.add(oldPassword);
        historyPswData = StringUtils.join(pswList, ",");
        return historyPswData;
    }

    */
/**
     * 重置密码
     * <p>Title: resetPassword</p>
     * <p>Description: </p>
     *
     * @param id
     * @return
     * @see IUserService resetPassword(java.lang.String, java.lang.String)
     *//*

    @Override
    public Result resetPassword(String id) {
        User sysUser = baseMapper.selectById(id);
        if (sysUser == null) {
            throw new ReturnFrontException("用户不存在");
        }
        Date date = ClockUtil.currentDate();
        User user = new User();
        user.setId(id);

        //获取随机密码
        //String[] resetPwds =  getResetPwd();
        //获取密码（随机密码或默认密码，默认随机）
        String[] resetPwds = adminMultipleService.getAddUserPasswordAndEncode();
        String newPassword = "";
        String sendMailPwd = "";
        if (null != resetPwds && resetPwds.length == 2) {
            newPassword = resetPwds[1];
            sendMailPwd = resetPwds[0];
        }

        String oldPassword = sysUser.getPassword();
        // 判断原始的旧密码有几个
//        if (StringUtils.isNotEmpty(sysUser.getHistoryPwd())) {
//            // 防止""情况分割出来长度也是1
//            int length = sysUser.getHistoryPwd().split(",").length;
//            if (length == 1) {
//                oldPassword = sysUser.getHistoryPwd() + "," + oldPassword;
//            } else if (length == 2) {
//                oldPassword = sysUser.getHistoryPwd().split(",")[1] + "," + oldPassword;
//            }
//            if (Arrays.toString(sysUser.getHistoryPwd().split(",")).contains(newPassword)) {
//                return Result.failed("修改的密码不能跟以前的密码重复");
//            }
//        }
        String historyPswData = processHistoryPsw(oldPassword,newPassword,sysUser.getHistoryPwd());
        //2021/4/13修改,重置密码相关字段；
        user.setOldPassword(oldPassword);
        user.setPassword(newPassword);
        user.setPwdErrorCount(0);
        user.setResetPwd("");
        //新增密码备份和密码唯一编码字段，安全3级要求，密码数据完整性和可恢复
        String expiredTime = paramService.getValueByParamKey(SysParamConstant.USER_CSPPASS_EXPIRED_TIME);
        if (!StringUtils.isEmpty(expiredTime)) {
            //user.setPwdExpiredTime(DateUtil.addMonths(date, Integer.valueOf(expiredTime)));
            //CSP平台的口令有效期是以月为单位，系统参数配置[账号休眠周期（月）]，需要调整成天。
            user.setPwdExpiredTime(DateUtil.addDays(date, Integer.valueOf(expiredTime)));
        }
        //数据设置为null,而不是空字符串
        baseMapper.update(user,new UpdateWrapper<User>().eq("id",user.getId()).set("history_pwd",null).set("password_bak",null).set("password_code",null));
        //重置密码发送邮箱。
        if (StrUtil.isNotBlank(sendMailPwd)) {
            adminMultipleService.sendPwdMail(sysUser.getUserName(), sendMailPwd, "重置密码信息");
        }
        return Result.succeed("修改成功");
    }


    public List<User> findResetUsers() {
        QueryWrapper<User> queryWrapper = new QueryWrapper<User>();
        queryWrapper.isNotNull("reset_pwd");
        queryWrapper.ne("reset_pwd", "");
        List<User> list = this.baseMapper.selectList(queryWrapper);

        for (User user : list) {
            user.setResetPwd(passwordEncoder.sm4Decrypt(user.getResetPwd()));
        }
        return list;
    }

    @Override
    public List<UserVo> findByOrgId(String pid) {
        return userDao.selectByOrgId(pid);
    }

    @Override
    public PageResult<User2Vo> findUsersAndOrgInfo(Long pageSize, Long limit, String keywordStr, String orgId) {
        if (pageSize == null) {
            pageSize = 1L;
        }
        if (limit == null) {
            limit = 10L;
        }
        Page<User2Vo> page = new Page<>(pageSize, limit);
        List<User2Vo> list = userDao.findUsersAndOrgInfo(page, keywordStr, orgId);
        return PageResult.<User2Vo>builder().data(list).code(0).count(page.getTotal()).build();
    }

    */
/**
     * 忘记密码
     *
     * @param mobile
     * @param userName
     * @param password
     * @return
     *//*

    @Override
    public Result forgotPsw(String mobile, String userName, String password) {
        if (StringUtils.isBlank(mobile)) {
            throw new ReturnFrontException("手机号为空");
        }
        if (StringUtils.isBlank(userName)) {
            throw new ReturnFrontException("用户名为空");
        }
        if (StringUtils.isBlank(password)) {
            throw new ReturnFrontException("密码为空");
        }
        //userName 国密2解密
        String deUserName = "";
        try {
            deUserName = passwordEncoder.sm2Decrypt(userName);
            mobile = passwordEncoder.sm2Decrypt(mobile);
        } catch (Exception e) {
            log.error("解密异常,{}", e.getMessage());
            throw new ReturnFrontException("解密异常，请联系管理员");
        }
        User user = userDao.selectOne(new QueryWrapper<User>().eq("user_name", deUserName));
        if (user == null) {
            throw new ReturnFrontException("用户不存在");
        }
        //手机号校验
        Digester md5 = new Digester(DigestAlgorithm.MD5);
        String mobileCode = md5.digestHex(mobile);
        if (!mobileCode.equals(user.getMobileCode())) {
            throw new ReturnFrontException("手机号与绑定手机号不一致");
        }
        //密码国密2解密 -> 国密4加密
        String dePassword = passwordEncoder.sm2Decrypt(password);
        String newPassword = passwordEncoder.sm4Encrypt(dePassword);
        User db = new User();
        db.setId(user.getId());
        db.setPassword(newPassword);
        db.setPasswordCode(SignUtil.getPwdSign(newPassword));
        db.setPasswordBak(newPassword);
        db.setPwdErrorCount(0);
        db.setPwdUpdateTime(new Date());
        db.setResetPwd("");
        db.setUpdateTime(new Date());
        userDao.updateById(db);
        return Result.succeed("成功");
    }

    */
/**
     * 获取当前用户信息
     * @return
     *//*

    @Override
    public LoginAppUser getCurrentUser() {
        LoginAppUser result = securityService.getCurrentUser();
//        LoginAppUser result = getCurrentAppUser(user, false);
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

    @Override
    public void userTypeChange(String id, String userType, Date effectiveTime, Date failureTime) {
        User user = new User();
        user.setId(id);
        user.setUserType(userType);
        user.setEffectiveTime(effectiveTime);
        user.setFailureTime(failureTime);
        baseMapper.updateById(user);

    }

    @Override
    public String userStatusChange(String id, Integer status, Date effectiveTime, Date failureTime, Date activationEffectiveTime) {
        String userName = null;
        User user = new User();
        user.setId(id);
        user.setStatus(status);
        if (effectiveTime != null) {
            user.setEffectiveTime(effectiveTime);
        }
        if (failureTime != null) {
            user.setFailureTime(failureTime);
        }
        if(activationEffectiveTime != null) {
        	user.setActivationEffectiveTime(activationEffectiveTime);
        }

        //锁定、注销、休眠，需要下线正在使用用户
        if (status == UserStatusEnum.LOCK.getCode() || status == UserStatusEnum.SLEEP.getCode() || status == UserStatusEnum.OFF.getCode()) {
            User dbuser = this.baseMapper.selectById(id);
            userName = dbuser.getUserName();
        }
        //激活：密码错误次数置空，
        if (status == UserStatusEnum.ACTIVE.getCode()) {
            user.setPwdErrorCount(0);
            user.setTempLockTime(null);
        }
        //状态变更，需要同步流程引擎
        User dbUser = userDao.selectById(user.getId());
        //新增记录到GAP系统同步接口表(开启流程引擎集成时才会写入表)
        gapSynIntService.saveSynInt(user.getId(), dbUser.getUserName(), gapSynIntService.getTYPE_USER(), gapSynIntService.getOP_TYPE_SAVE_UPDATE());

        baseMapper.updateById(user);
        return userName;
    }

    @Override
    public PageResult<User> findUsers(Map<String, Object> params) {
        Page<User> page = new Page<>(MapUtils.getInteger(params, "page"), MapUtils.getInteger(params, "limit"));
        String orderField = MapUtils.getString(params, "orderField");
        String orderType = MapUtils.getString(params, "orderType");
        if (org.apache.commons.lang3.StringUtils.isNotBlank(orderField)) {
            page.addOrder(new OrderItem[]{"asc".equalsIgnoreCase(orderType) ? OrderItem.asc(StrUtil.toUnderlineCase(orderField)) : OrderItem.desc(StrUtil.toUnderlineCase(orderField))});
        }else {
//        if (!"createTime".equalsIgnoreCase(StrUtil.toUnderlineCase(orderField))) {
            page.addOrder(new OrderItem[]{OrderItem.asc("sort"),OrderItem.desc("create_time")});
        }
        //存在机构ID，需要递归查询所有子级ID
        if (null != params.get("orgId")) {
            String orgId = params.get("orgId").toString();
            if (StrUtil.isNotBlank(orgId)) {
                List<String> orgIdList = new ArrayList<String>();
                //递归查询所有ORGID
                //有数据权限分配
                if(!CollectionUtils.isEmpty((Collection<?>) params.get("orgIdentList"))){
                    List<Orgnization> list = this.orgnizationService.list(new QueryWrapper<Orgnization>().in("org_ident", (Collection<?>) params.get("orgIdentList")));
                    orgIdList = list.stream().map(item -> item.getId()).collect(Collectors.toList());
                    params.put("orgIdList", orgIdList);
                }else{ //无数据权限分配
                    this.getAllOrgIdByParent(orgIdList, orgId);
                    if (orgIdList.size() > 0) {
                        //包含子级，则添本身，采用IN方式查询，否则使用orgId =
                        orgIdList.add(orgId);
                        params.put("orgIdList", orgIdList);
                    }
                }
            }
        }
        params.remove("orgIdentList");
        List<User> list = baseMapper.findDetailList(page, params);//findList
        long total = page.getTotal();
        if (total > 0) {
            List<String> userIds = new ArrayList<String>();// list.stream().map(User::getId).collect(Collectors.toList());
            for (User u : list) {
                userIds.add(u.getId());
            }
            if (CollectionUtil.isNotEmpty(userIds)) {
                List<Role> sysRoles = userRoleService.findRolesByUserIds(userIds);
                list.forEach(u -> {
                    u.setRoles(sysRoles.stream().filter(r -> !ObjectUtils.notEqual(u.getId(), r.getUserId())).collect(Collectors.toList()));
                    //敏感信息不暴露
                    u.setPassword(null);
                    u.setHistoryPwd(null);
                    u.setResetPwd(null);
                    u.setPasswordBak(null);
                    u.setPasswordCode(null);
                    u.setIdcardNoCode(null);
                    u.setMobileCode(null);

                    String mobile = u.getMobile();
                    String idCardNo = u.getIdcardNo();
                    String email = u.getEmail();

                    */
/**
                     * 默认电话号，身份证号和邮箱读取时进行国密4解密，再进行国密2(B)加密
                     * 如果失败，则邮箱直接国密2(B)加密，电话号和身份证号进行国密2解密，在进行国密2(B)加密
                     *//*

                    if (StringUtils.isNotBlank(mobile)) {
//                        mobile = passwordEncoder.mobileDecrypt(mobile);
                        u.setMobile(passwordEncoder.mobileDecrypt(mobile, u));
                    }

                    if (StringUtils.isNotBlank(idCardNo)) {
//                        idCardNo = passwordEncoder.idCardNoDecrypt(idCardNo);
                        u.setIdcardNo(passwordEncoder.idCardNoDecrypt(idCardNo, u));
                    }

                    if (StringUtils.isNotBlank(email)) {
//                        email = passwordEncoder.emailDecrypt(email);
                        u.setEmail(passwordEncoder.emailDecrypt(email, u));
                    }
                });
            }

        }
        return PageResult.<User>builder().data(list).code(0).count(total).build();
    }

    @Override
    public List<Role> findRolesByUserId(String userId) {
        return userRoleService.findRolesByUserId(userId, null);
    }

    @Override
    public Result updateEnabled(Map<String, Object> params) {
        String id = MapUtils.getString(params, "id");
        Boolean enabled = MapUtils.getBoolean(params, "enabled");

        User appUser = baseMapper.selectById(id);
        if (appUser == null) {
            return Result.failed("用户不存在");
        }
        appUser.setEnabled(enabled);
        appUser.setUpdateTime(new Date());

        int i = baseMapper.updateById(appUser);
        log.info("修改用户：{}", appUser);

        return i > 0 ? Result.succeed(appUser, "更新成功") : Result.failed("更新失败");
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean delUser(String id) {
        userRoleService.deleteUserRole(id, null);
        if (enable) {
            //流程引擎同步
            User user = this.baseMapper.selectById(id);
            //新增记录到GAP系统同步接口表(开启流程引擎集成时才会写入表)
            gapSynIntService.saveSynInt(user.getId(), user.getUserName(), gapSynIntService.getTYPE_USER(), gapSynIntService.getOP_TYPE_DELETE(), user.getUserName(), "");
        }

        //删除用户改为注销，不进行物理删除
        User dbUser = new User();
        dbUser.setId(id);
        dbUser.setStatus(UserStatusEnum.OFF.getCode());//改为注销
        dbUser.setUpdateTime(new Date());
        //return baseMapper.deleteById(id) > 0;
        return baseMapper.updateById(dbUser) > 0;
    }

    @Override
    public Boolean updateUserById(User user) {
        int i = userDao.updateById(user);
        return i > 0 ? true : false;
    }

//    @Override
//    @Transactional
//    public Result batchUpdateUser(User user, String optUserId) {
//        Date date = ClockUtil.currentDate();
//        List<User> users = new ArrayList<>();
//        List<Schedule> schedules = new ArrayList<>();
//        List<String> ids = Arrays.asList(user.getId().split(","));
//        //是否进行审核
//        boolean auditTag = true;
//        for (String id : ids) {
//            User dbUser = baseMapper.selectById(id);
//            //添加一条审核记录
//            Schedule schedule = new Schedule();
//            JSONObject json = new JSONObject();
//            User userTemp = new User();
//            userTemp.setId(id);
//            if (StringUtils.isNotEmpty(user.getUserType())) {
//                userTemp.setUserType(user.getUserType());
//                //修改用户类型
//                schedule.setType(CommonConstant.AUDIT_ACCOUNT_TYPE_CHANGE);
//                String typeLabel = this.getTypeLabel(user.getUserType());
//                schedule.setName("修改用户[" + dbUser.getUserName() + "]变更用户类型[" + typeLabel + "]");
//                json.put("userType", user.getUserType());
//                //判断是否临时账户
//                if (!dbUser.getUserType().equals(user.getUserType()) && CommonConstant.USERTYPE_TEMPORARY.equals(user.getUserType())) {
//                    //正式账户改成临时账户
//                    userTemp.setEffectiveTime(date);
//                    userTemp.setFailureTime(DateUtil.addMonths(date, 3));
//                    json.put("effectiveTime", userTemp.getEffectiveTime());
//                    json.put("failureTime", userTemp.getFailureTime());
//                }
//            }
//            if (user.getStatus() != null) {
//                userTemp.setStatus(user.getStatus());
//                //修改用户状态
//                schedule.setType(CommonConstant.AUDIT_USER_STATUS_CHANGE);
//                String statusLabel = this.getStatusLabel(user.getStatus());
//                schedule.setName("修改用户[" + dbUser.getUserName() + "]变更用户状态为[" + statusLabel + "]");
//                json.put("status", user.getStatus());
//                if(UserStatusEnum.ACTIVE.getCode() == user.getStatus()) {//状态激活，修改激活时间
//                	//获取参数激活有效时间
//                	String activationEffectivePeriod =  paramService.getValueByParamKey(SysParamConstant.USER_ACTIVATION_PERIOD_KEY);
//                	Integer userActivationPeriod = StrUtil.isBlank(activationEffectivePeriod) ? 5 : Integer.parseInt(activationEffectivePeriod);
//                	userTemp.setActivationEffectiveTime(DateUtil.addMinutes(new Date(), userActivationPeriod));
//                	json.put("activationEffectiveTime", userTemp.getActivationEffectiveTime());
//                }
//                if (CommonConstant.USERTYPE_TEMPORARY.equals(dbUser.getUserType())
//                        && UserStatusEnum.SLEEP.equals(dbUser.getStatus())
//                        && UserStatusEnum.ACTIVE.equals(user.getStatus())) {
//                    //休眠状态重新激活，生效时间和失效时间重新计算
//                    userTemp.setEffectiveTime(date);
//                    userTemp.setFailureTime(DateUtil.addMonths(date, 3));
//                    json.put("effectiveTime", userTemp.getEffectiveTime());
//                    json.put("failureTime", userTemp.getFailureTime());
//                }
//            }
//            if (user.getStatus() == null && StringUtils.isEmpty(user.getUserType())) {
//                //重置密码
//                auditTag = false;
//                String oldPassword = dbUser.getPassword();
//                userTemp.setOldPassword(oldPassword);
//                userTemp.setHistoryPwd(oldPassword);
//                //String initPwd = paramService.getValueByParamKey(SysParamConstant.DEF_USER_CSPPASS);
//                //获取随机密码
//                //String[] resetpwds = getResetPwd();
//                //获取密码（随机密码或默认密码，默认随机）
//                String[] resetpwds = adminMultipleService.getAddUserPasswordAndEncode();
//                String initPwd = "";
//                if (null != resetpwds && resetpwds.length > 1) {
//                    initPwd = resetpwds[1];
//                }
//
//                //userTemp.setPassword(passwordEncoder.encode(CommonConstant.DEF_USER_PASSWORD));
//                userTemp.setPassword(initPwd);
//                userTemp.setResetPwd(initPwd);
//
//                //新增密码备份和密码唯一编码字段，安全3级要求，密码数据完整性和可恢复
//                userTemp.setPasswordBak(initPwd);
//                if (StrUtil.isNotBlank(initPwd)) {
//                    String passwordCode = SignUtil.getPwdSign(initPwd);
//                    userTemp.setPasswordCode(passwordCode);
//                }
//
//                String expiredTime = paramService.getValueByParamKey(SysParamConstant.USER_CSPPASS_EXPIRED_TIME);
//                if (!StringUtils.isEmpty(expiredTime)) {
//                    //CSP平台的口令有效期是以月为单位，系统参数配置[账号休眠周期（月）]，需要调整成天。
//                    userTemp.setPwdExpiredTime(DateUtil.addDays(date, Integer.valueOf(expiredTime)));
//                }
//            }
//            if (auditTag) {
//                //修改用户状态、修改用户类型 均进行审核
//                schedule.setObjectId(userTemp.getId());
//                //未审核
//                schedule.setStatus(CommonConstant.AUDIT_UNREVIEWED);
//                json.put("id", id);
//                schedule.setContent(JSONObject.toJSONString(json));
//                schedule.setCreateTime(new Date());
//                schedule.setCreator(optUserId);
//                schedules.add(schedule);
//            }
//            users.add(userTemp);
//        }
//        if (!auditTag) {
//            this.updateBatchById(users);
//            return Result.succeed("更新成功");
//        } else {
//            schedulesService.saveBatch(schedules);
//            return Result.succeed("处理成功，等待审核后方能生效");
//        }
//    }

    @Override
    @Transactional
    @CspOperLog(description = "用户管理-用户重置密码", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.EDITOR)
    public Result updateUserResetpwd(User user, String optUserId) {
        Date date = ClockUtil.currentDate();
        List<User> users = new ArrayList<>();
        List<Schedule> schedules = new ArrayList<>();
        List<String> ids = Arrays.asList(user.getId().split(","));
        //是否进行审核
        boolean auditTag = true;
        for (String id : ids) {
            User dbUser = baseMapper.selectById(id);
            if (dbUser == null) {
                throw new ReturnFrontException("用户不存在");
            }
            //添加一条审核记录
            Schedule schedule = new Schedule();
            JSONObject json = new JSONObject();
            User userTemp = new User();
            userTemp.setId(id);
            if (user.getStatus() == null && StringUtils.isEmpty(user.getUserType())) {
                //重置密码
                auditTag = false;
                Result result = this.resetPassword(dbUser.getId());
                if (result.getCode() != 0) {
                    throw new ReturnFrontException(result.getMsg());
                }
            }
            if (auditTag) {
                //修改用户状态、修改用户类型 均进行审核
                schedule.setObjectId(userTemp.getId());
                //未审核
                schedule.setStatus(CommonConstant.AUDIT_UNREVIEWED);
                json.put("id", id);
                schedule.setContent(JSONObject.toJSONString(json));
                schedule.setCreateTime(new Date());
                schedule.setCreator(optUserId);
                schedules.add(schedule);
            }
            users.add(userTemp);
        }
        if (!auditTag) {
            this.updateBatchById(users);
            return Result.succeed("更新成功");
        } else {
            schedulesService.saveBatch(schedules);
            return Result.succeed("处理成功，等待审核后方能生效");
        }
    }

    @Override
    @Transactional
    @CspOperLog(description = "用户管理-修改用户类型", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.EDITOR)
    public Result updateUserType(User user, String optUserId) {
        Date date = ClockUtil.currentDate();
        List<User> users = new ArrayList<>();
        List<Schedule> schedules = new ArrayList<>();
        List<String> ids = Arrays.asList(user.getId().split(","));
        //是否进行审核
        boolean auditTag = true;
        for (String id : ids) {
            User dbUser = baseMapper.selectById(id);
            //添加一条审核记录
            Schedule schedule = new Schedule();
            JSONObject json = new JSONObject();
            User userTemp = new User();
            userTemp.setId(id);
            if (StringUtils.isNotEmpty(user.getUserType())) {
                userTemp.setUserType(user.getUserType());
                //修改用户类型
                schedule.setType(CommonConstant.AUDIT_ACCOUNT_TYPE_CHANGE);
                String typeLabel = this.getTypeLabel(user.getUserType());
                schedule.setName("修改用户[" + dbUser.getUserName() + "]变更用户类型[" + typeLabel + "]");
                json.put("userType", user.getUserType());
                //判断是否临时账户
                if (!dbUser.getUserType().equals(user.getUserType()) && CommonConstant.USERTYPE_TEMPORARY.equals(user.getUserType())) {
                    //正式账户改成临时账户
                    userTemp.setEffectiveTime(date);
                    userTemp.setFailureTime(DateUtil.addMonths(date, 3));
                    json.put("effectiveTime", userTemp.getEffectiveTime());
                    json.put("failureTime", userTemp.getFailureTime());
                }
            }

            if (auditTag) {
                //修改用户状态、修改用户类型 均进行审核
                schedule.setObjectId(userTemp.getId());
                //未审核
                schedule.setStatus(CommonConstant.AUDIT_UNREVIEWED);
                json.put("id", id);
                schedule.setContent(JSONObject.toJSONString(json));
                schedule.setCreateTime(new Date());
                schedule.setCreator(optUserId);
                schedules.add(schedule);
            }
            users.add(userTemp);
        }
        if (!auditTag) {
            this.updateBatchById(users);
            return Result.succeed("更新成功");
        } else {
            schedulesService.saveBatch(schedules);
            return Result.succeed("处理成功，等待审核后方能生效");
        }
    }

    @Override
    @Transactional
    @CspOperLog(description = "用户管理-修改用户状态", eventType = EventTypeEnum.SYS, operEvent = OperEventEnum.EDITOR)
    public Result updateUserStatus(User user, String optUserId) {
        Date date = ClockUtil.currentDate();
        List<User> users = new ArrayList<>();
        List<Schedule> schedules = new ArrayList<>();
        List<String> ids = Arrays.asList(user.getId().split(","));
        //是否进行审核
        boolean auditTag = true;
        for (String id : ids) {
            User dbUser = baseMapper.selectById(id);
            //添加一条审核记录
            Schedule schedule = new Schedule();
            JSONObject json = new JSONObject();
            User userTemp = new User();
            userTemp.setId(id);
            if (user.getStatus() != null) {
                userTemp.setStatus(user.getStatus());
                //修改用户状态
                schedule.setType(CommonConstant.AUDIT_USER_STATUS_CHANGE);
                String statusLabel = this.getStatusLabel(user.getStatus());
                schedule.setName("修改用户[" + dbUser.getUserName() + "]变更用户状态为[" + statusLabel + "]");
                json.put("status", user.getStatus());
                if(UserStatusEnum.ACTIVE.getCode() == user.getStatus()) {//状态激活，修改激活时间
                	//获取参数激活有效时间
                	String activationEffectivePeriod =  paramService.getValueByParamKey(SysParamConstant.USER_ACTIVATION_PERIOD_KEY);
                	Integer userActivationPeriod = StrUtil.isBlank(activationEffectivePeriod) ? 0 : Integer.parseInt(activationEffectivePeriod);
                	userTemp.setActivationEffectiveTime(DateUtil.addMinutes(new Date(), userActivationPeriod));
                	json.put("activationEffectiveTime", userTemp.getActivationEffectiveTime());
                }
                if (CommonConstant.USERTYPE_TEMPORARY.equals(dbUser.getUserType())
                        && dbUser.getStatus() == UserStatusEnum.SLEEP.getCode()
                        && UserStatusEnum.ACTIVE.getCode() == user.getStatus()) {
                    //休眠状态重新激活，生效时间和失效时间重新计算
                    userTemp.setEffectiveTime(date);
                    userTemp.setFailureTime(DateUtil.addMonths(date, 3));
                    json.put("effectiveTime", userTemp.getEffectiveTime());
                    json.put("failureTime", userTemp.getFailureTime());
                }
            }
            if (auditTag) {
                //修改用户状态、修改用户类型 均进行审核
                schedule.setObjectId(userTemp.getId());
                //未审核
                schedule.setStatus(CommonConstant.AUDIT_UNREVIEWED);
                json.put("id", id);
                schedule.setContent(JSONObject.toJSONString(json));
                schedule.setCreateTime(new Date());
                schedule.setCreator(optUserId);
                schedules.add(schedule);
            }
            users.add(userTemp);
        }
        if (!auditTag) {
            this.updateBatchById(users);
            return Result.succeed("更新成功");
        } else {
            schedulesService.saveBatch(schedules);
            return Result.succeed("处理成功，等待审核后方能生效");
        }
    }

    //1正式，0 临时
    private String getTypeLabel(String type) {
        String label = "";
        switch (type) {
            case "0":
                label = "临时";
                break;
            case "1":
                label = "正式";
                break;
        }
        return label;
    }

    private String getStatusLabel(Integer status) {
        String label = "";
        switch (status) {
            case 0:
                label = "未激活";
                break;
            case 1:
                label = "已激活";
                break;
            case 2:
                label = "已锁定";
                break;
            case 3:
                label = "已休眠";
                break;
            case 4:
                label = "已注销";
                break;
        }
        return label;
    }

    @Override
    public List<User> findUsersByRoleCode(String roleCode) {
        return userRoleService.findUsersByRoleCode(roleCode);
    }

    @Override
    public int clearErrorCountUser(Date dateTime) {
        return userDao.clearErrorCountUser(dateTime);
    }

    @Override
    public int unlockUser(Integer statusActive, Integer statusLock, Date dateTime) {
        return userDao.unlockUser(statusActive, statusLock, dateTime);
    }

    @Override
    public int sleepTempUser(Integer statusSleep, Integer userType, Date dateTime) {
        return userDao.sleepTempUser(statusSleep, userType, dateTime);
    }

    @Override
    public int sleepNoLoginThreeMonthAgoUser(Integer statusSleep, Integer statusOff, Date dateTime) {
        return userDao.sleepNoLoginThreeMonthAgoUser(statusSleep, statusOff, dateTime);
    }

    @Override
    public int offNoLoginOneYearAgoUser(Integer statusOff, Date dateTime) {
        return userDao.offNoLoginOneYearAgoUser(statusOff, dateTime);
    }

    @Override
    public List<User> findWillBeOffUserList(Integer statusOff, Integer statusSleep, Date dateTime) {
        return userDao.findWillBeOffUserList(statusOff, statusSleep, dateTime);
    }


    */
/**************私有方法*******************//*

    private void getAllOrgIdByParent(List<String> result, String orgId) {
        if (StrUtil.isNotBlank(orgId)) {
            List<Orgnization> list = orgnizationService.getListByPid(orgId);
            if (null != list && list.size() > 0) {
                for (Orgnization org : list) {
                    String id = org.getId();
                    result.add(id);
                    this.getAllOrgIdByParent(result, id);
                }
            }
        }
    }

    */
/**
     * 判断两个list 是否一致
     *//*

    private static boolean checkDiffrent(List<String> list, List<String> list1) {
        if (list.size() != list1.size()) {
            return false;
        }
        for (String str : list) {
            if (!list1.contains(str)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Map<String, Object> getPwdRule() {
        return adminMultipleService.getPwdRule();
    }

    @Override
    public User getFullUserByUserName(String userName) {
        User loginAppUser = this.selectByUserName(userName);
        if(null == loginAppUser) {
        	return null;
        }
        //查询角色信息
        List<Role> queryRoleListByUserId = userDao.queryRoleListByUserId(loginAppUser.getId());

        loginAppUser.setRoles(queryRoleListByUserId);
        //查询用户机构关联表
        List<OrgUser> orgList = orgUserService.getListByUserId(loginAppUser.getId());
        if (!CollectionUtils.isEmpty(orgList)) {
            OrgUser org = orgList.get(0);//默认取一个机构信息；
            loginAppUser.setOrgId(org.getOrgId());
            Orgnization orgEntity = orgnizationService.getById(org.getOrgId());
            if (null != orgEntity) {
                loginAppUser.setOrgCode(orgEntity.getCode());
                loginAppUser.setOrgName(orgEntity.getName());
                //简称
                loginAppUser.setShortName(orgEntity.getShortName());
                Orgnization companyEntity = orgnizationService.getById(orgEntity.getCompanyId());

                if (null != companyEntity) {
                    loginAppUser.setCompanyCode(companyEntity.getCompanyCode());
                    loginAppUser.setCompanyId(companyEntity.getCompanyId());
                    loginAppUser.setCompanyName(companyEntity.getCompanyName());
                    loginAppUser.setProvince(companyEntity.getProvince());
                    loginAppUser.setProvinceCode(companyEntity.getProvinceCode());
                    loginAppUser.setProvinceName(companyEntity.getProvinceName());
                    loginAppUser.setCity(companyEntity.getCity());
                    loginAppUser.setCityCode(companyEntity.getCityCode());
                    loginAppUser.setCityName(companyEntity.getCityName());
                    loginAppUser.setCountry(companyEntity.getCountry());
                    loginAppUser.setCountryCode(companyEntity.getCountryCode());
                    loginAppUser.setCountryName(companyEntity.getCountryName());

                    loginAppUser.setCompanyClass(companyEntity.getCompanyClass());
                    loginAppUser.setCompanyLevel(companyEntity.getCompanyLevel());
                    loginAppUser.setCompanyType(companyEntity.getCompanyType());

                }
            }
        }
        return loginAppUser;
    }

    public boolean existMobile(String mobileCode) {
        QueryWrapper<User> queryWrapper1 = new QueryWrapper<User>();
        queryWrapper1.eq("mobile_code", mobileCode);
        int count = this.count(queryWrapper1);
        if (count > 0) {
            return true;
        }
        return false;
    }

	@Override
	public Result saveRoleToUser(UserRoleDto dto) {
		List<Schedule> scheduleList = new ArrayList<>();
        List<UserRole> roleUsers = new ArrayList<>();
		String auditMsg = null;
		for(String id : dto.getIds()) {
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("userId", id);
			map.put("isMobile", dto.getIsMobile());
			map.put("roleIds", dto.getRoleIds());
			User userRole = userRoleService.selectRoleListByUserId(map);
			if(userRole != null) {
				if((CollectionUtils.isEmpty(userRole.getRoles())) || (!CollectionUtils.isEmpty(userRole.getRoles()) && userRole.getRoles().size() != dto.getRoleIds().size())) { //修改了角色分配
					List<Role> roleList = userRoleService.findRolesByUserId(id, dto.getIsMobile() == 1 ? 0 : 1);//添加一条审核记录
					List<String> roleIds = roleList.stream().map(Role::getId).collect(Collectors.toList());
					roleIds.addAll(dto.getRoleIds());//移动和pc端角色拼接 审批时会删除用户角色关联表所有记录
					Schedule schedule = new Schedule();
		            JSONObject json = new JSONObject();
		            //修改账号角色变更审核
		            schedule.setType(CommonConstant.AUDIT_USER_ROLE_CHANGE);
		            schedule.setName("修改用户[" + userRole.getUserName() + "]进行角色变更");
		            json.put("id", userRole.getId());
		            json.put("roleId", StringUtils.join(roleIds.toArray(), ","));
		            schedule.setContent(JSONObject.toJSONString(json));
		            schedule.setCreateTime(new Date());
                    User loginUser = securityService.getLoginUser(request, false);
		            schedule.setCreator(loginUser.getId());
		            schedule.setObjectId(userRole.getId());
		            scheduleList.add(schedule);
				}
//				else {
//		            userRoleService.deleteUserRole(userRole.getId(), null);
//		            if (!CollectionUtils.isEmpty(dto.getRoleIds())) {
//		                dto.getRoleIds().forEach(item -> roleUsers.add(new UserRole(userRole.getId(), item.toString())));
//		            }
//				}
			}

		}
		if(!CollectionUtils.isEmpty(scheduleList)) {
			schedulesService.saveBatch(scheduleList);
			auditMsg = "处理成功，等待审核后方能生效";
		}
//		if(!CollectionUtils.isEmpty(roleUsers)) {
//			userRoleService.saveBatch(roleUsers);
//		}
		String msg = StrUtil.isNotBlank(auditMsg) ? auditMsg : "操作成功";
        return Result.succeed(msg);
	}

    @Override
    public Object getCurrentResByUser(HttpServletRequest request) {
        LoginAppUser currentUser = securityService.getCurrentUser();
        List<Role> roles = currentUser.getRoles();
        if (CollectionUtil.isEmpty(roles)) {
            return Collections.emptyList();
        }

//        List<Resource> res = resSerivce.findByRoleCodesAndHidden(roles.parallelStream().map(Role::getRoleCode).collect(Collectors.toSet()), CommonConstant.MENU);
        List<Resource> menus = currentUser.getResList();
        if (!CollectionUtils.isEmpty(menus)) {
            //过滤掉资源信息，只返回菜单给前端
            menus = menus.stream().filter(item->item.getType() == 1).collect(Collectors.toList());
        }
        List<ResourceVo> miniMenus = ResUtil.copyResToVo(menus);
        List<ResourceVo> treeMenus = ResUtil.miniTreeBuilder(miniMenus);

        //通过判断是csp转发，来确定是爱国网请求
        if(VerifyUtil.JudgeIsCspForward(request)) {
            return Result.succeed(treeMenus);
        }else {
            return treeMenus;
        }
    }
}
*/
