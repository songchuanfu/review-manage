package com.yirong.review.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.admin.dao.OrgnizationDao;
import com.yirong.csp.admin.dao.UserRoleDao;
import com.yirong.csp.common.entity.Orgnization;
import com.yirong.csp.common.entity.Role;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.exception.BusinessException;
import com.yirong.csp.common.pwdEncoder.SMUtilService;
import com.yirong.csp.common.service.IUserService;
import com.yirong.csp.common.service.impl.BaseServiceImpl;
import com.yirong.csp.common.utils.DateUtils;
import com.yirong.csp.common.utils.IpUtils;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.review.constant.WeiboGlobeConstants;
import com.yirong.review.dao.AccountDao;
import com.yirong.review.dao.TaskBackDao;
import com.yirong.review.dao.TaskBackFileDao;
import com.yirong.review.dao.TaskManageDao;
import com.yirong.review.entity.*;
import com.yirong.review.es.config.EsSearchConfig;
import com.yirong.review.es.model.EsArticleData;
import com.yirong.review.es.model.EsRequestModel;
import com.yirong.review.es.service.IEsService;
import com.yirong.review.exception.ErrorCodeException;
import com.yirong.review.service.ITaskBackFileService;
import com.yirong.review.service.ITaskBackService;
import com.yirong.review.service.IUserPointsService;
import com.yirong.review.util.ChannelCodeUrlUtils;
import com.yirong.review.util.FileUtils;
import com.yirong.review.util.SeleniumUtils;
import com.yirong.review.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.openqa.selenium.*;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import weibo4j.Comments;
import weibo4j.model.Comment;

import java.io.File;
import java.util.*;


@Slf4j
@Service
public class TaskBackServiceImpl extends BaseServiceImpl<TaskBackDao, TaskBack> implements ITaskBackService {
    @Autowired
    private TaskBackFileDao taskBackFileDao;
    @Autowired
    private IEsService esService;
    @Autowired
    private OrgnizationDao orgnizationDao;
    @Autowired
    private IUserService userService;
    @Autowired
    private ITaskBackFileService taskBackFileService;
    @Autowired
    private TaskManageDao taskManageDao;
    @Autowired
    private AccountDao accountDao;
    @Autowired
    private IUserPointsService userPointsService;

//    @Autowired
//    private IRBACService rbacService;

    @Autowired
    private UserRoleDao userRoleDao;


    @Value("${csp.sm.sm2PrivateKey}")
    private String sm2PrivateKey;
    @Value("${review.file.proxy-pass}")
    private String proxyPass;
    @Value("${review.selenium.driverPath}")
    private String driverPath;
    @Autowired
    private SMUtilService passwordEncoder;
    @Value("${review.file.dir}")
    private String fileDir;

    @Override
    public TaskBack selectByTaskAndUserId(String excuteBackTable, String taskid, String userid) {
        return this.baseMapper.selectByTaskAndUserId(excuteBackTable,taskid,userid);
    }

    @Override
    public TaskBack selectById(String excuteBackTable, String id) {
        return this.baseMapper.selectById(excuteBackTable,id);
    }

    @Override
    public List<TaskBack> selectByTaskId(Page<TaskBack> page, Map<String, Object> params) {
        return this.baseMapper.selectByTaskId(page,params);
    }

    @Override
    public List<TaskBackFile> selectFileByBackId(String fileExcuteBackTable, String backid) {
        return this.baseMapper.selectFileByBackId(fileExcuteBackTable,backid);
    }

    @Override
    public List<TaskBack> getBackCountByTaskId(String excuteBackTable, String taskId) {
        return this.baseMapper.getBackCountByTaskId(excuteBackTable,taskId);
    }

    @Override
    public TaskBack saveOrUpdateBack(TaskBack taskBack, User user, String excuteBackTable) {
        // taskBack.setExcuteBackTable("rm_task_execute_back_" + excuteBackTable);
        taskBack.setExcuteBackTable("rm_task_execute_back");

        if(StringUtils.isEmpty(taskBack.getId())){
            taskBack.setId(UUID.randomUUID().toString().replaceAll("-",""));
            taskBack.setUnitId(user.getCompanyId());
            taskBack.setUnitName(user.getCompanyName());
            taskBack.setUserId(user.getId());
            taskBack.setUserName(user.getFullName());
            taskBack.setDeptId(user.getOrgId());
            taskBack.setDeptName(user.getOrgName());
            taskBack.setCity(user.getCity());
            taskBack.setCountry(user.getCountry());
            taskBack.setProvince(user.getProvince());
            taskBack.setCreateBy(user.getId());
            taskBack.setCreateTime(new Date());
            taskBack.setUpdateTime(new Date());
            this.baseMapper.insertData(taskBack);
        }else{
            taskBack.setUpdateBy(user.getId());
            taskBack.setUpdateTimestr(DateUtils.formatDate(new Date(),"yyyy-MM-dd hh:mm:ss"));
            if (taskBack.getCreateTime() != null){
                taskBack.setCreateTimestr(DateUtils.formatDate(taskBack.getCreateTime(),"yyyy-MM-dd hh:mm:ss"));
            }else{
                if (!"1".equals(taskBack.getScoreFlag())){
                    taskBack.setCreateBy(user.getId());
                    taskBack.setCreateTimestr(DateUtils.formatDate(new Date(),"yyyy-MM-dd hh:mm:ss"));
                }
            }
            this.baseMapper.updateDataById(taskBack);
        }

        // String fileTable = "rm_task_back_file_"+excuteBackTable;
        String fileTable = "rm_task_back_file";

        if(taskBack.getRemoveFiles()!=null && taskBack.getRemoveFiles().size()>0){
            List<String> remoFileArr = taskBack.getRemoveFiles();
            for(String removeFileId : remoFileArr){
                taskBackFileService.deleteFile(removeFileId,fileTable);
            }
        }
        //保存文件关系
        if (taskBack.getTaskBackFiles() != null && taskBack.getTaskBackFiles().size() > 0) {
            for (int i = 0; i < taskBack.getTaskBackFiles().size(); i++) {
                TaskBackFile fileInfo = taskBack.getTaskBackFiles().get(i);
                if (null != fileInfo) {
                    fileInfo.setExcuteBackTable(fileTable);
                    fileInfo.setBackId(taskBack.getId());
                    fileInfo.setGroupType(taskBack.getUploadType().get(i));
                    fileInfo.setUpdateTimestr(DateUtils.formatDate(new Date(),"yyyy-MM-dd hh:mm:ss"));
                    if (fileInfo.getCreateTime() != null){
                        fileInfo.setCreateTimestr(DateUtils.formatDate(fileInfo.getCreateTime(),"yyyy-MM-dd hh:mm:ss"));
                    }
                    taskBackFileDao.updateDataById(fileInfo);
                }
            }
        }

        return taskBack;
    }

    @Transactional
    @Override
    public void saveBackEs(List<TaskExecute> taskExecuteList,TaskManage taskManage) {
        try {
            //1、先保存数据库
            if (taskExecuteList == null){
                log.error("执行范围列表taskExecuteList为空");
                return;
            }

            if (taskManage == null){
                log.error("任务发布实体taskManage为空");
                return;
            }

//            TaskManage newTaskManage = taskManageDao.selectById(taskManage.getId());
            List<EsArticleData> esList = new ArrayList<>();
            for (TaskExecute taskExecute: taskExecuteList){
                if (taskExecute.getExcuteType().equals("0")){//执行范围0人员 1单位 2角色
                    User user = userService.getById(taskExecute.getGroupId());
                    user = getUserInfoById(user);
                    TaskBack taskBack = getSaveTaskBack(taskManage,user,taskExecute.getId());
//                    TaskBack taskBack = new TaskBack();
//                    taskBack.setId(UUID.randomUUID().toString().replaceAll("-",""));
//                    taskBack.setExcuteBackTable("rm_task_execute_back_" + newTaskManage.getExcuteBackTable());
//                    taskBack.setTaskId(taskManage.getId());
//                    taskBack.setExecuteId(taskExecute.getId());
//                    taskBack.setBackStatus("0");
//                    taskBack.setCreateTime(new Date());
//                    taskBack.setUserId(taskExecute.getGroupId());
//                    taskBack.setUserName(taskExecute.getGroupName());
//                    taskBack.setCreateBy(taskExecute.getGroupId());
//                    taskBack.setProvince(user.getProvince());
//                    taskBack.setCity(user.getCity());
//                    taskBack.setCountry(user.getCountry());
//                    taskBack.setUnitId(user.getCompanyId());
//                    taskBack.setUnitName(user.getCompanyName());
//                    taskBack.setDeptId(user.getOrgId());
//                    taskBack.setDeptName(user.getOrgName());
                    this.baseMapper.insertData(taskBack);

                    //ES保存数据封装
                    esList.add(getESsaveData(taskBack,taskManage));
                }else if (taskExecute.getExcuteType().equals("1")){
                    //根据单位id查询单位下的所有人员，并根据roleCode刷选
                    Map<String, Object> params = new HashMap<>();
                    params.put("page",1L);
                    params.put("limit",10000L);
                    params.put("orgId",taskExecute.getGroupId());
                    List<User> backUsers = userService.findUsers(params).getData();

//                    String roleCode = taskManage.getRoleCode();
                    for(User user1: backUsers){
//                        List<Role> roles =  user1.getRoles();
                        user1 = getUserInfoById(user1);
//                        if (StringUtils.isBlank(roleCode)){
                        TaskBack taskBack = getSaveTaskBack(taskManage,user1,taskExecute.getId());
                        this.baseMapper.insertData(taskBack);
                        //ES保存数据封装
                        esList.add(getESsaveData(taskBack,taskManage));
//                            continue;
//                        }
//                        for(Role role: roles){
//                            if (roleCode.indexOf(role.getRoleCode())>=0){
//                                TaskBack taskBack = getSaveTaskBack(taskManage,user1,taskExecute.getId());
//
////                                TaskBack taskBack = new TaskBack();
////                                taskBack.setId(UUID.randomUUID().toString().replaceAll("-",""));
////                                taskBack.setTaskId(taskManage.getId());
////                                taskBack.setExecuteId(taskExecute.getId());
////                                taskBack.setBackStatus("0");
////                                taskBack.setCreateTime(new Date());
////                                taskBack.setExcuteBackTable("rm_task_execute_back_" + newTaskManage.getExcuteBackTable());
////                                taskBack.setUserId(user1.getId());
////                                taskBack.setUserName(user1.getFullName());
////                                taskBack.setCreateBy(user1.getId());
////                                taskBack.setProvince(user1.getProvince());
////                                taskBack.setCity(user1.getCity());
////                                taskBack.setCountry(user1.getCountry());
////                                taskBack.setUnitId(user1.getCompanyId());
////                                taskBack.setUnitName(user1.getCompanyName());
////                                taskBack.setDeptId(user1.getOrgId());
////                                taskBack.setDeptName(user1.getOrgName());
//                                this.baseMapper.insertData(taskBack);
//                                //ES保存数据封装
//                                esList.add(getESsaveData(taskBack,taskManage));
//                                break;
//                            }
//                        }
                    }
                }else {//按角色类型
                    //根据单位id查询单位下的所有人员，并根据roleCode刷选
                    Map<String, Object> params = new HashMap<>();
                    params.put("page",1L);
                    params.put("limit",10000L);
                    params.put("orgId",taskExecute.getUnitId());
                    List<User> backUsers = userService.findUsers(params).getData();

                    String roleCode = taskExecute.getGroupId();
                    for(User user1: backUsers){
                        List<Role> roles =  user1.getRoles();
                        user1 = getUserInfoById(user1);
//                        if (StringUtils.isBlank(roleCode)){
//                            TaskBack taskBack = getSaveTaskBack(taskManage,user1,taskExecute.getId());
//                            this.baseMapper.insertData(taskBack);
//                            //ES保存数据封装
//                            esList.add(getESsaveData(taskBack,taskManage));
//                            continue;
//                        }
                        for(Role role: roles){
                            if (roleCode.indexOf(role.getRoleCode())>=0){
                                TaskBack taskBack = getSaveTaskBack(taskManage,user1,taskExecute.getId());

                                this.baseMapper.insertData(taskBack);
                                //ES保存数据封装
                                // esList.add(getESsaveData(taskBack,taskManage));
                                break;
                            }
                        }
                    }
                }
            }

            //2、再保存ES
            // 不再保存es
/*            if (!esList.isEmpty()){
                esService.addBatch(esList);
//                esService.add(esList.get(0));
            }else{
                log.error("ES保存数据为空");
            }*/
        }catch (Exception e){
            log.error("保存数据库ES异常",e);
        }
    }

    private TaskBack getSaveTaskBack(TaskManage taskManage,User user,String taskExecuteId){
        TaskBack taskBack = new TaskBack();
        taskBack.setId(UUID.randomUUID().toString().replaceAll("-",""));
        taskBack.setTaskId(taskManage.getId());
        taskBack.setExecuteId(taskExecuteId);
        taskBack.setBackStatus("0");
//        taskBack.setCreateTime(new Date());
        // 不做分表
        // taskBack.setExcuteBackTable("rm_task_execute_back_" + taskManage.getExcuteBackTable());
        taskBack.setExcuteBackTable("rm_task_execute_back");
        taskBack.setUserId(user.getId());
        taskBack.setUserName(user.getFullName());
//        taskBack.setCreateBy(user.getId());
        taskBack.setProvince(user.getProvince());
        taskBack.setCity(user.getCity());
        taskBack.setCountry(user.getCountry());
        taskBack.setUnitId(user.getCompanyId());
        taskBack.setUnitName(user.getCompanyName());
        taskBack.setDeptId(user.getOrgId());
        taskBack.setDeptName(user.getOrgName());

        return taskBack;
    }

    private EsArticleData getESsaveData(TaskBack taskBack,TaskManage taskManage){
        EsArticleData esEntity = new EsArticleData();
        esEntity.setId(taskBack.getId());
        esEntity.setTaskId(taskManage.getId());
        esEntity.setExecuteId(taskBack.getExecuteId());
        esEntity.setUserId(taskBack.getUserId());
        esEntity.setUserName(taskBack.getUserName());
        esEntity.setUnitId(taskBack.getUnitId());
        esEntity.setPublishorId(taskManage.getPublishorId());
        esEntity.setPublishorName(taskManage.getPublishorName());
        esEntity.setPublishTime(taskManage.getPublishTime()==null? null:DateUtils.formatDate(taskManage.getPublishTime(),"yyyy-MM-dd HH:mm:ss"));
        /**
         * 执行人单位名称
         */
        esEntity.setUnitName(taskBack.getUnitName());
        /**
         * 执行人部门id
         */
        esEntity.setDeptId(taskBack.getDeptId());
        /**
         * 执行人部门名称
         */
        esEntity.setDeptName(taskBack.getDeptName());
        /**
         * 执行人所属省公司
         */
        esEntity.setProvince(taskBack.getProvince());
        /**
         * 执行人所属市公司
         */
        esEntity.setCity(taskBack.getCity());
        /**
         * 执行人所属县公司
         */
        esEntity.setCountry(taskBack.getCountry());
        /**
         * 执行人评论
         */
        esEntity.setCommentTxt(taskBack.getCommentTxt());
        /**
         * 执行人id
         */
        //任务发布自动生成的反馈数据，不需要创建人等信息，执行人其操作数据时再生成
//        esEntity.setCreateBy(taskBack.getCreateBy());
//        /**
//         * 执行时间
//         */
//        esEntity.setCreateTime(taskBack.getCreateTime()==null? null:DateUtils.formatDate(taskBack.getCreateTime(),"yyyy-MM-dd HH:mm:ss"));
//        /**
//         * 更新人
//         */
//        esEntity.setUpdateBy(taskBack.getUpdateBy());
//        /**
//         * 更新时间
//         */
//        esEntity.setUpdateTime(taskBack.getUpdateTime()==null? null: DateUtils.formatDate(taskBack.getUpdateTime(),"yyyy-MM-dd HH:mm:ss"));
        /**
         * 执行状态0未完成 1完成
         */
        esEntity.setBackStatus(taskBack.getBackStatus());

        /**
         * 任务标题
         */
        esEntity.setTitle(taskManage.getTitle());
        /**
         * 任务链接
         */
        esEntity.setTaskUrl(taskManage.getTaskUrl());
        /**
         * 期限开始时间
         */
        esEntity.setBeginTime(taskManage.getBeginTime()==null? null:DateUtils.formatDate(taskManage.getBeginTime(),"yyyy-MM-dd HH:mm:ss"));
        /**
         * 期限结束时间
         */
        esEntity.setEndTime(taskManage.getEndTime()==null? null:DateUtils.formatDate(taskManage.getEndTime(),"yyyy-MM-dd HH:mm:ss"));
        /**
         * 完成方式0手动 1自动
         */
        esEntity.setDoneMethod(taskManage.getDoneMethod());
        /**
         * 任务说明
         */
        esEntity.setRemark(taskManage.getRemark());
        /**
         * 发布状态0草稿 1已发布 2撤销
         */
        esEntity.setPublishStatus(taskManage.getPublishStatus());
        /**
         * 执行状态0执行中 1完成
         */
        esEntity.setExecuteStatus(taskManage.getExecuteStatus());
        /**
         * 删除标识0正常 1删除
         */
        esEntity.setDelFlag("0");
//        esEntity.setScore(taskBack.getScore());
//        esEntity.setScoreFlag(taskBack.getScoreFlag());
        /**
         * 执行反馈表名
         */
        esEntity.setExcuteBackTable(taskManage.getExcuteBackTable());
        /**
         * 分享渠道编号(英文逗号隔开字典task_chanel)
         */
        esEntity.setShareChannelCode(taskManage.getShareChannelCode());
        /**
         * 分享渠道名称(英文逗号隔开字典task_chanel)
         */
        esEntity.setShareChannelName(taskManage.getShareChannelName());
        /**
         * 任务要求编号(英文逗号隔开字典task_demand)
         */
        esEntity.setDemandCode(taskManage.getDemandCode());
        /**
         * 任务要求名称(英文逗号隔开字典task_demand)
         */
        esEntity.setDemandName(taskManage.getDemandName());
        /**
         * 执行反馈预期总数
         */
        esEntity.setExcuteBackCount(taskManage.getExcuteBackCount());
        /**
         * 执行反馈说明
         */
        esEntity.setBackRemark(taskBack.getBackRemark());
        /**
         * 角色code，逗号分隔
         */
        esEntity.setRoleCode(taskManage.getRoleCode());
        esEntity.setRoleName(taskManage.getRoleCode());
        return esEntity;
    }


    private User getUserInfoById(User user){
        Orgnization orgEntity = orgnizationDao.findOrgByUserId(user.getId());
//        Orgnization orgEntity = (Orgnization)this.orgnizationDao.selectById(user.getOrgId());
        if (null != orgEntity) {
            user.setOrgId(orgEntity.getId());
            user.setOrgCode(orgEntity.getCode());
            user.setOrgName(orgEntity.getName());
            user.setShortName(orgEntity.getShortName());
            Orgnization companyEntity = (Orgnization)this.orgnizationDao.selectById(orgEntity.getCompanyId());
            if (null != companyEntity) {
                user.setCompanyCode(companyEntity.getCompanyCode());
                user.setCompanyId(companyEntity.getCompanyId());
                user.setCompanyName(companyEntity.getCompanyName());
                user.setProvince(companyEntity.getProvince());
                user.setProvinceCode(companyEntity.getProvinceCode());
                user.setProvinceName(companyEntity.getProvinceName());
                user.setCity(companyEntity.getCity());
                user.setCityCode(companyEntity.getCityCode());
                user.setCityName(companyEntity.getCityName());
                user.setCountry(companyEntity.getCountry());
                user.setCountryCode(companyEntity.getCountryCode());
                user.setCountryName(companyEntity.getCountryName());
                user.setCompanyClass(companyEntity.getCompanyClass());
                user.setCompanyLevel(companyEntity.getCompanyLevel());
                user.setCompanyType(companyEntity.getCompanyType());
            }else{
                user.setCompanyCode(orgEntity.getCompanyCode());
                user.setCompanyId(orgEntity.getCompanyId());
                user.setCompanyName(orgEntity.getCompanyName());
                user.setProvince(orgEntity.getProvince());
                user.setProvinceCode(orgEntity.getProvinceCode());
                user.setProvinceName(orgEntity.getProvinceName());
                user.setCity(orgEntity.getCity());
                user.setCityCode(orgEntity.getCityCode());
                user.setCityName(orgEntity.getCityName());
                user.setCountry(orgEntity.getCountry());
                user.setCountryCode(orgEntity.getCountryCode());
                user.setCountryName(orgEntity.getCountryName());
                user.setCompanyClass(orgEntity.getCompanyClass());
                user.setCompanyLevel(orgEntity.getCompanyLevel());
                user.setCompanyType(orgEntity.getCompanyType());
            }
        }
        List roles= this.userRoleDao.findRolesByUserId(user.getId(), 0);
//        if ("APP".equals(ClientType)) {
//            roles = this.userRoleDao.findRolesByUserId(user.getId(), 1);
//        } else {
//            roles = this.userRoleDao.findRolesByUserId(user.getId(), 0);
//        }

        user.setRoles(roles);
        return user;
    }

    @Transactional
    @Override
    public void delBackEs(String taskId) throws Exception{
        //先删除执行范围
        TaskManage taskManage = taskManageDao.selectById(taskId);
        // this.baseMapper.deleteDataByTaskId("rm_task_execute_back_"+taskManage.getExcuteBackTable(),taskId);
        this.baseMapper.deleteDataByTaskId("rm_task_execute_back",taskId);

        EsRequestModel model = new EsRequestModel();
        model.setTaskId(taskId);
        BoolQueryBuilder queryBuilder = this.esService.createQueryBuilder(model);
        this.esService.deleteByQuery(queryBuilder);
    }

    @Transactional
    @Override
    public void updateBackEs(TaskBack taskBack) throws Exception{ //完成任务默认5分
        if (taskBack.getScore() == null){
            taskBack.setScore(5);
            taskBack.setScoreFlag("0");
        }
        User user = taskBack.getUser();

        TaskBack entity=this.saveOrUpdateBack(taskBack,user,taskBack.getExcuteBackTable());

        //自动评论
        String taskId = entity.getTaskId();
        TaskManage taskManage = taskManageDao.selectById(taskId);
        if ("1".equals(entity.getBackStatus()) && "1".equals(taskManage.getDoneMethod())){
            String comment = entity.getCommentTxt();
            //获取任务链接
            String url = taskManage.getTaskUrl();
            //根据任务链接获取渠道编号
            String channelCode = ChannelCodeUrlUtils.getChannelCodeByUrl(url);
            if(StringUtil.isNullOrEmpty(channelCode)){
                throw new ErrorCodeException("渠道编号为空taskId=" + taskId);
            }

            //获取用户渠道账号密码或token
            QueryWrapper<Account> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("create_by",user.getId());
            queryWrapper.eq("channel_code",channelCode);
            queryWrapper.eq("del_status","0");
            queryWrapper.orderByDesc("create_time");
            List<Account> accountList = accountDao.selectList(queryWrapper);
            if (accountList.isEmpty()){
                log.error("自动评论用户账号表为空,userId="+user.getId());
                throw new ErrorCodeException("自动评论渠道账号为空,userId="+user.getId());
            }else{
                if (StringUtil.isNotNullOrEmpty(url)){
                    if (url.startsWith("https://m.weibo.cn/")
                            || url.startsWith("https://weibo.com/")){//微博
                        try {
                            String accessToken = accountList.get(0).getAccessToken();
                            if (StringUtil.isNullOrEmpty(accessToken)){
                                log.error("自动评论用户账号表accessToken为空,accountId="+accountList.get(0).getId());
                                throw new ErrorCodeException("自动评论用户账号表accessToken为空,accountId="+accountList.get(0).getId());
                            }else{
                                String articleId = getWeiBoArticleId(url, taskId);//获取微博id
                                if (StringUtil.isNullOrEmpty(articleId)) {
                                    throw new ErrorCodeException("自动评论-获取微博id为空: " + url);
                                }
                                // ip 服务器ip地址 不能是192，或者127本地地址
                                String rip = IpUtils.getServerIp();
                                //设置评论人
                                Comments cm = new Comments(WeiboGlobeConstants.BASE_URL, accessToken);
                                //创建评论
                                Comment co = cm.createComment(comment, articleId, rip);
                                log.info("微博自动反馈信息：" + co.toString());
                            }
                        } catch (Exception e){
                            throw new ErrorCodeException("自动评论-微博失败：" + e.getMessage());
                        }
                    }else if (url.indexOf("bbs.tianya.cn")>0){//天涯论坛
//                        try {
//                            String accountName = accountList.get(0).getAccountName();
//                            accountName = passwordEncoder.sm2Decrypt(accountName);
//                            String pwd = accountList.get(0).getAccountPwd();
//                            pwd = passwordEncoder.sm2Decrypt(pwd);
//                            publishTianYa(url,accountName,pwd,comment,entity.getId(),taskManage.getExcuteBackTable(),user.getId());
//                        }catch (Exception e){
//                            throw new Exception("天涯自动错误信息：",e);
//                        }
                    }else if (url.startsWith("https://view.inews.qq.com")
                            || url.startsWith("https://new.qq.com")){//腾讯新闻
                        try {
                            String accessToken = accountList.get(0).getAccessToken();
                            if (StringUtil.isNullOrEmpty(accessToken)){
                                log.error("腾讯新闻自动评论用户账号表accessToken为空,accountId="+accountList.get(0).getId());
                                throw new ErrorCodeException("腾讯新闻自动评论用户账号表accessToken为空,accountId="+accountList.get(0).getId());
                            }else{
                                publishTengXunNews(url,accessToken,comment,entity.getId(),taskManage.getExcuteBackTable(),user.getId());
                            }
                        }catch (Exception e){
                            throw new ErrorCodeException("自动评论-腾讯新闻失败：" + e.getMessage());
                        }
                    }else if (url.startsWith("https://www.sohu.com/")){//搜狐新闻
                        try {
                            String accountName = accountList.get(0).getAccountName();
                            accountName = passwordEncoder.sm2Decrypt(accountName);
                            String pwd = accountList.get(0).getAccountPwd();
                            pwd = passwordEncoder.sm2Decrypt(pwd);
                            publishSohuNews(url,accountName,pwd,comment,entity.getId(),taskManage.getExcuteBackTable(),user.getId());
                        }catch (Exception e){
                            throw new ErrorCodeException("自动评论-搜狐新闻(网页版)失败：" + e.getMessage());
                        }
                    }else if (url.startsWith("https://www.thepaper.cn/")
                            || url.startsWith("https://m.thepaper.cn/")){//澎湃新闻
                        try {
                            String accessToken = accountList.get(0).getAccessToken();
                            if (StringUtil.isNullOrEmpty(accessToken)){
                                log.error("澎湃新闻自动评论用户账号表accessToken为空,accountId="+accountList.get(0).getId());
                                throw new ErrorCodeException("澎湃新闻自动评论用户账号表accessToken为空,accountId="+accountList.get(0).getId());
                            }else{
                                publishThepaperNews(url,accessToken,comment,entity.getId(),taskManage.getExcuteBackTable(),user.getId());

                            }
                        }catch (Exception e){
                            throw new ErrorCodeException("自动评论-澎湃新闻失败：" + e.getMessage());
                        }
                    }else if (url.startsWith("https://c.m.163.com/")
                            || url.startsWith("https://www.163.com/")){//网易新闻
                        try {
                            String accessToken = accountList.get(0).getAccessToken();
                            if (StringUtil.isNullOrEmpty(accessToken)){
                                log.error("网易新闻自动评论用户账号表accessToken为空,accountId="+accountList.get(0).getId());
                                throw new ErrorCodeException("网易新闻自动评论用户账号表accessToken为空,accountId="+accountList.get(0).getId());
                            }else{
                                publishWangYiNews(url,accessToken,comment,entity.getId(),taskManage.getExcuteBackTable(),user.getId());
                            }
                        }catch (Exception e){
                            throw new ErrorCodeException("自动评论-网易新闻失败：" + e.getMessage());
                        }
                    }else if (url.indexOf("tieba.baidu.com")>0){//百度贴吧
                        try {
                            String accessToken = accountList.get(0).getAccessToken();
                            if (StringUtil.isNullOrEmpty(accessToken)){
                                log.error("百度贴吧自动评论用户账号表accessToken为空,accountId="+accountList.get(0).getId());
                                throw new ErrorCodeException("百度贴吧自动评论用户账号表accessToken为空,accountId="+accountList.get(0).getId());
                            }else{
                                publishBaiduTieba(url,accessToken,comment,entity.getId(),taskManage.getExcuteBackTable(),user.getId());
                            }

                        }catch (Exception e){
                            throw new ErrorCodeException("自动评论-百度贴吧失败：" + e.getMessage());
                        }
                    }else if (url.startsWith("https://www.toutiao.com/")//今日头条
                            || url.startsWith("https://m.toutiao.com/")){
                        try {
                            String accessToken = accountList.get(0).getAccessToken();
                            if (StringUtil.isNullOrEmpty(accessToken)){
                                log.error("今日头条自动评论用户账号表accessToken为空,accountId="+accountList.get(0).getId());
                                throw new ErrorCodeException("今日头条自动评论用户账号表accessToken为空,accountId="+accountList.get(0).getId());
                            }else{
                                publishToutiao(url,accessToken,comment,entity.getId(),taskManage.getExcuteBackTable(),user.getId());
                            }

                        }catch (Exception e){
                            throw new BusinessException("自动评论-今日头条失败：" + e.getMessage());
                        }
                    }
                }else{
                    log.error("任务链接为空,taskid="+taskId);
                    throw new ErrorCodeException("任务链接为空,taskid="+taskId);
                }
            }
        }

        //计算当前任务是否已全部人执行完毕
        String executeStatus = "0";
        //获取该任务下所有执行数据量
//        int totalNum = this.baseMapper.selectCountByTaskId(taskBack.getExcuteBackTable(),taskBack.getTaskId(),"");
        //获取该任务下没有执行的数据量
        int todoNum = this.baseMapper.selectCountByTaskId(taskBack.getExcuteBackTable(),taskBack.getTaskId(),"0");
        if (todoNum ==0){
            UpdateWrapper<TaskManage> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("id",taskBack.getTaskId());
            updateWrapper.set("execute_status","2");
            executeStatus = "2";
            taskManageDao.update(null,updateWrapper);
        }else{
            UpdateWrapper<TaskManage> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("id",taskBack.getTaskId());
            updateWrapper.set("execute_status","1");
            executeStatus = "1";
            taskManageDao.update(null,updateWrapper);
        }

        // 完成任务，增加积分
        UserPoints userPoints = new UserPoints();
        userPoints.setUserId(user.getId());
        userPoints.setJfNum(taskBack.getScore());
        userPoints.setKind("完成网评任务");
        userPoints.setTaskId(taskBack.getTaskId());
        
        userPointsService.deleteByTaskId(userPoints.getTaskId(), userPoints.getUserId());

        userPoints.setRemark("完成任务，增加积分");
        userPoints.setCreateTime(new Date());
        userPoints.setCreateBy(user.getId());
        userPointsService.saveOrUpdateUserPoints(userPoints);

        // 不保存es
        //保存ES
        /*EsArticleData esArticleData = new EsArticleData();
        esArticleData.setId(taskBack.getId());
        esArticleData.setEsId(taskBack.getId());
        esArticleData.setEsIndexName(EsSearchConfig.indexName);
        esArticleData.setEsTypeName(EsSearchConfig.indexTypes[0]);
        esArticleData.setBackStatus(taskBack.getBackStatus());
        esArticleData.setExecuteStatus(executeStatus);
        if (StringUtils.isNotBlank(taskBack.getCreateBy())){
            esArticleData.setCreateBy(taskBack.getCreateBy());
        }
        if (StringUtils.isNotBlank(taskBack.getCreateTimestr())){
            esArticleData.setCreateTime(taskBack.getCreateTimestr());
        }

        esArticleData.setUpdateBy(user.getId());
        esArticleData.setUpdateTime(taskBack.getUpdateTimestr());
        esArticleData.setCommentTxt(taskBack.getCommentTxt());
        esArticleData.setScore(taskBack.getScore());
        esArticleData.setScoreFlag(taskBack.getScoreFlag());
        UpdateResponse updateResponse = esService.update(esArticleData);
        updateResponse.status();*/
    }

    /**
     * 获取微博id
     * @param url
     * @param taskId
     * @return
     * @throws Exception
     */
    private String getWeiBoArticleId(String url,String taskId) throws Exception{
        String articleId = "";
        if (StringUtil.isNullOrEmpty(url)){
            throw new Exception("微博链接为空,taskid="+taskId);
        }
        if (url.indexOf("?")>-1){
            url = url.substring(0,url.indexOf("?"));//url存在问号，截取问号左边的字符串
        }
        if (url.startsWith("https://m.weibo.cn/")){//微博app链接https://m.weibo.cn/2810373291/4772556316346388?
            articleId = url.substring(url.lastIndexOf("/")+1);
        }else if (url.startsWith("https://weibo.com/")){//微博网页版链接https://weibo.com/6171674423/LvgOUDcFI?
            String webWeiboId = url.substring(url.lastIndexOf("/")+1);
            OkHttpClient client = new OkHttpClient().newBuilder()
                    .followRedirects(false)
                    .build();
            Request request = new Request.Builder()
                    .url("https://weibo.com/ajax/statuses/show?id="+webWeiboId)
                    .method("GET", null)
//                    .addHeader("Cookie", "XSRF-TOKEN=xzU3IqwWVfAByokyQZNnUtMZ")
                    .build();
            Response response = client.newCall(request).execute();
            int statusCode = response.code();
            if (statusCode != 200) {
                log.error("HTTP请求未成功，请求地址:" + url + "响应结果信息：" + response);

            } else {
                String reponseContent = response.body().string();

                JSONObject jsonObject = JSON.parseObject(reponseContent);
                articleId = jsonObject.getString("idstr");

            }
        }

        return articleId;
    }


    /**
     * 天涯论坛(天涯网页有bug，不能认证手机号，导致无法登录)
     * @param url 稿件链接
     * @param account 天涯论坛账号
     * @param pwd 天涯论坛密码
     * @param comment 评论
     * @param backId 任务处理反馈表id
     * @param excuteBackTable 任务处理反馈表扩展名
     * @param userId 评论用户的userId
     * @throws Exception
     */
    private void publishTianYa(String url,String account,String pwd,String comment,String backId,String excuteBackTable,String userId) throws Exception{
//        String driverPath = "http://192.168.18.156:19207/selenium/wd/hub";//测试服务器安装docker的selenium镜像
//            String driverPath = "D:\\chromedriver.exe";
//        String url = "http://bbs.tianya.cn/post-travel-864297-1.shtml";
        //app端链接：https://bbs.tianya.cn/m/post_share_weilun.jsp?id=541598&item=26&f=a（来自天涯社区客户端）
        //PC端链接：http://bbs.tianya.cn/post-26-541598-1.shtml
        //如果是app端链接，需要转换成pc端链接
        if (url.indexOf("id=")>0 && url.indexOf("item=")>0){
            String id= url.substring(url.indexOf("id=")+1,url.indexOf("&item="));
            String item = url.substring(url.indexOf("item=")+1,url.indexOf("&f="));
            url = "http://bbs.tianya.cn/post-" +item + "-" + id + "-1.shtml";
        }
        log.info("driverPath=" + driverPath);
        WebDriver driver = null;
        try {
            driver = SeleniumUtils.getWebDriver(driverPath);
            driver.manage().window().maximize();

            driver.get(url);

            Thread.sleep(3000);
            ((RemoteWebDriver)driver).findElementById("js_login").click();//打开登录页面
            Thread.sleep(3000);
            String js = "document.querySelector(\".normal-login-tab\").click()";//选择账号密码登入
            ((JavascriptExecutor)driver).executeScript(js);
            ((RemoteWebDriver)driver).findElementByName("vwriter").sendKeys(account);//输入账号
            ((RemoteWebDriver)driver).findElementByName("vpassword").sendKeys(pwd);//输入密码
            ((RemoteWebDriver)driver).findElementByCssSelector(".loginWin-submit-btn").click();//点击登录
            Thread.sleep(3000);
            ((RemoteWebDriver)driver).findElementById("textAreaContainer").sendKeys(comment);//输入评论
            ((RemoteWebDriver)driver).findElementByCssSelector(".common-submitBtn").click();//点击评论

            //获取评论截屏，并把图片保存到服务器，关联当前任务处理反馈表
            fileDir = fileDir.endsWith("/") ? fileDir : fileDir + File.separator;
            String fileExt = ".png";
            String fileName = FileUtils.getFileName(fileExt);
            String filePath = "taskback/" + DateUtil.format(new Date(),"yyyy/MM/dd/");
            String pfileDir = FileUtils.getFileDir(fileDir, filePath+"/"+fileName);
            Thread.sleep(1000);
            Long width = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollWidth");
            Long height = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollHeight");
            driver.manage().window().setSize(new Dimension(width.intValue(), height.intValue()));
            Thread.sleep(1000);
            File file = FileUtil.writeBytes(((RemoteWebDriver)driver).getScreenshotAs(OutputType.BYTES), new File(pfileDir));
            driver.quit();//退出  ChromeDriver
            //        Document urlDocument = SeleniumUtils.getUrlDocument(driver, url, 3000);
            saveFileInfo(fileName,filePath,fileExt,file.length(),backId,excuteBackTable,userId);//保存文件表数据
//        TaskBackFile fileInfo = new TaskBackFile();
//        fileInfo.setId(UUID.randomUUID().toString().replaceAll("-",""));
//        fileInfo.setOrigName(fileName);
//        fileInfo.setBackId(backId);
//        fileInfo.setFileSize(file.length());
//        fileInfo.setFileType("taskBackFile");
//        fileInfo.setFileExt(fileExt);
//        fileInfo.setExcuteBackTable("rm_task_back_file_" + excuteBackTable);
//        fileInfo.setCreateBy(userId);
//        fileInfo.setCreateTime(new Date());
//        fileInfo.setFileName(fileName);
//        fileInfo.setFilePath(filePath + fileName);
//        fileInfo.setUrl(proxyPass + filePath + fileName);
//        fileInfo.setUploadUrl(proxyPass + filePath + fileName);
//        taskBackFileDao.insertData(fileInfo);
        }catch (Exception e){
            throw new Exception(e);
        }finally {
            if (driver != null)driver.quit();//退出  ChromeDriver
        }

    }

    /**
     * 腾讯新闻
     * @param url 稿件链接
     * @param accessToken 腾讯新闻认证accessToken
     * @param comment 评论
     * @param backId 任务处理反馈表id
     * @param excuteBackTable 任务处理反馈表扩展名
     * @param userId 评论用户的userId
     * @throws Exception
     */
    private void publishTengXunNews(String url,String accessToken,String comment,String backId,String excuteBackTable,String userId) throws Exception{
//        String driverPath = "http://192.168.18.156:19207/selenium/wd/hub";//测试服务器安装docker的selenium镜像
//            String driverPath = "D:\\chromedriver.exe";
//        String url = "https://new.qq.com/omn/20220608/20220608A01CQD00.html";
        //app端链接：https://view.inews.qq.com/a/20220608A01CQD00?uid=137460210&chlid=news_news_top&c_buffer=aid%3D20220608A01CQD00%3Bappver%3D6.8.60%3Bts%3D1654649603426&sign=AAwVlkfZmkfhl4g40drP1isBwNWOGL0XyTnYJgqPwnj6euMapgSDt%2F4HlnICFrq1XsOhZJYwiOY2vxW5Tpq%3D&shareto=wx
        //PC端链接：https://new.qq.com/omn/20220608/20220608A01CQD00.html
        //如果是app端链接，需要转换成pc端链接
        if (url.startsWith("https://view.inews.qq.com")){
            int wIndex = url.indexOf("?");
            String subUrl = url;
            if (wIndex>0){
                subUrl = subUrl.substring(0,wIndex);//https://view.inews.qq.com/a/20220608A01CQD00
            }

            String id= subUrl.substring(subUrl.lastIndexOf("/")+1,subUrl.length());//20220608A01CQD00
            if (id.length()<=8){
                throw new Exception("腾讯新闻app端任务链接格式异常【url="+url+"，backId="+backId+"，userId="+userId+"】");
            }
            String strDate = id.substring(0,8);

            url = "https://new.qq.com/omn/" +strDate + "/" + id + ".html";
        }

        WebDriver driver = null;
        try {
            driver = SeleniumUtils.getWebDriver(driverPath);
            driver.manage().window().maximize();

            driver.get(url);

            JSONObject jsonObject = JSONObject.parseObject(accessToken);

            Iterator iter = jsonObject.entrySet().iterator();
            while (iter.hasNext()) {
                Map.Entry entry = (Map.Entry) iter.next();
                Cookie cookie = new Cookie(entry.getKey().toString(),entry.getValue().toString(),".qq.com","/",new Date(9999,12,30));
                driver.manage().addCookie(cookie);
            }

            Thread.sleep(2000);
            driver.navigate().refresh();

            Thread.sleep(2000);
            String id= url.substring(url.lastIndexOf("/")+1,url.length());//20220608A01CQD00.html
            if (id.indexOf("V") == 8){//视频稿
                ((JavascriptExecutor) driver).executeScript("window.scrollTo(0,document.getElementById(\"Comment\").scrollHeight+300)");
            }else{
                ((JavascriptExecutor) driver).executeScript("window.scrollTo(0,document.body.scrollHeight)");
            }
            Thread.sleep(1000);
            String handle = driver.getWindowHandle();
            driver = ((RemoteWebDriver)driver).switchTo().frame("commentIframe");

            ((RemoteWebDriver)driver).findElementById("J_Textarea").sendKeys(comment);//输入评论
            ((RemoteWebDriver)driver).findElementById("J_PostBtn").click();//点击评论
            Thread.sleep(2000);
            //获取评论截屏，并把图片保存到服务器，关联当前任务处理反馈表
            fileDir = fileDir.endsWith("/") ? fileDir : fileDir + File.separator;
            String fileExt = ".png";
            String fileName = FileUtils.getFileName(fileExt);
            String filePath = "taskback/" + DateUtil.format(new Date(),"yyyy/MM/dd/");
            String pfileDir = FileUtils.getFileDir(fileDir, filePath+"/"+fileName);

            ((RemoteWebDriver)driver).findElementByCssSelector(".J_userCenter").click();//打开我的评论
            driver = ((RemoteWebDriver)driver).switchTo().window(handle);
//            Thread.sleep(3000);
//            Long width = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollWidth");
//            Long height = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollHeight");
//            driver.manage().window().setSize(new Dimension(width.intValue(), height.intValue()));
            Thread.sleep(1000);
            File file = FileUtil.writeBytes(((RemoteWebDriver)driver).getScreenshotAs(OutputType.BYTES), new File(pfileDir));

            driver.quit();//退出  ChromeDriver

            saveFileInfo(fileName,filePath,fileExt,file.length(),backId,excuteBackTable,userId);//保存文件表数据

        }catch (Exception e){
            throw new Exception(e);
        }finally {
            if (driver != null)driver.quit();//退出  ChromeDriver
        }

    }


    /**
     * 搜狐新闻
     * @param url 稿件链接
     * @param account 腾讯新闻账号
     * @param pwd 腾讯新闻密码
     * @param comment 评论
     * @param backId 任务处理反馈表id
     * @param excuteBackTable 任务处理反馈表扩展名
     * @param userId 评论用户的userId
     * @throws Exception
     */
    private void publishSohuNews(String url,String account,String pwd,String comment,String backId,String excuteBackTable,String userId) throws Exception{
        WebDriver driver = null;
        try {
            driver = SeleniumUtils.getWebDriver(driverPath);
            driver.manage().window().maximize();
            driver.get(url);
            Thread.sleep(3000);

            ((RemoteWebDriver)driver).findElementByCssSelector(".c-submit-btn-unlogin").click();//打开登录页面
            String js = "$(\".login-pop .title\").find(\"ul\").find(\"li\").eq(0).click()";//选择账号密码登入
            ((JavascriptExecutor)driver).executeScript(js);
            ((RemoteWebDriver)driver).findElementByCssSelector(".user-input").sendKeys(account);//输入账号
            ((RemoteWebDriver)driver).findElementByCssSelector(".password-input").sendKeys(pwd);//输入密码
            ((RemoteWebDriver)driver).findElementByCssSelector(".login-bn").click();//点击登录
            Thread.sleep(3000);
            ((RemoteWebDriver)driver).findElementByCssSelector(".c-comment-textbox").sendKeys(comment);
            ((RemoteWebDriver)driver).findElementByCssSelector(".c-submit-btn").click();//点击发布
            Thread.sleep(1000);
            //获取评论截屏，并把图片保存到服务器，关联当前任务处理反馈表
            fileDir = fileDir.endsWith("/") ? fileDir : fileDir + File.separator;
            String fileExt = ".png";
            String fileName = FileUtils.getFileName(fileExt);
            String filePath = "taskback/" + DateUtil.format(new Date(),"yyyy/MM/dd/");
            String pfileDir = FileUtils.getFileDir(fileDir, filePath+"/"+fileName);

//            Thread.sleep(3000);
//            Long width = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollWidth");
//            Long height = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollHeight");
//            driver.manage().window().setSize(new Dimension(width.intValue(), height.intValue()));
            Thread.sleep(1000);
            File file = FileUtil.writeBytes(((RemoteWebDriver)driver).getScreenshotAs(OutputType.BYTES), new File(pfileDir));
            driver.quit();//退出  ChromeDriver
            //        Document urlDocument = SeleniumUtils.getUrlDocument(driver, url, 3000);
            saveFileInfo(fileName,filePath,fileExt,file.length(),backId,excuteBackTable,userId);//保存文件表数据
        }catch (Exception e){
            throw new Exception(e);
        }finally {
            if(driver != null)driver.quit();//退出  ChromeDriver
        }

    }

    /**
     * 澎湃新闻
     * @param url 稿件链接
     * @param accessToken 澎湃新闻token
     * @param comment 评论
     * @param backId 任务处理反馈表id
     * @param excuteBackTable 任务处理反馈表扩展名
     * @param userId 评论用户的userId
     * @throws Exception
     */
    private void publishThepaperNews(String url,String accessToken,String comment,String backId,String excuteBackTable,String userId) throws Exception{
        //如果是app端链接，需要转换成pc端链接
        if (url.startsWith("https://m.thepaper.cn/")){
            url = url.replaceAll("https://m.thepaper.cn","https://www.thepaper.cn");
        }

        WebDriver driver = null;
        try {
            driver = SeleniumUtils.getWebDriver(driverPath);
            driver.manage().window().maximize();
            driver.get(url);

            JSONObject jsonObject = JSONObject.parseObject(accessToken);

            Iterator iter = jsonObject.entrySet().iterator();
            while (iter.hasNext()) {
                Map.Entry entry = (Map.Entry) iter.next();
                Cookie cookie = new Cookie(entry.getKey().toString(),entry.getValue().toString(),".thepaper.cn","/",new Date(9999,12,30));
                driver.manage().addCookie(cookie);
            }

            Thread.sleep(3000);
            driver.navigate().refresh();

            Thread.sleep(3000);
            ((RemoteWebDriver)driver).findElementById("comment").sendKeys(comment);
            ((RemoteWebDriver)driver).findElementByCssSelector(".index_submit__iSwPL").click();//点击发布
            Thread.sleep(2000);
            //获取评论截屏，并把图片保存到服务器，关联当前任务处理反馈表
            fileDir = fileDir.endsWith("/") ? fileDir : fileDir + File.separator;
            String fileExt = ".png";
            String fileName = FileUtils.getFileName(fileExt);
            String filePath = "taskback/" + DateUtil.format(new Date(),"yyyy/MM/dd/");
            String pfileDir = FileUtils.getFileDir(fileDir, filePath+"/"+fileName);

//            Thread.sleep(3000);
//            Long width = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollWidth");
//            Long height = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollHeight");
//            driver.manage().window().setSize(new Dimension(width.intValue(), height.intValue()));
            Thread.sleep(1000);
            List<WebElement> elementList = ((RemoteWebDriver)driver).findElementsByCssSelector(".comment_title");//定位到新评论元素
            if (elementList != null && elementList.size()>1){
                String js = "window.scrollTo(0,document.querySelectorAll(\".comment_title\")[1].offsetTop-100)";
                ((JavascriptExecutor) driver).executeScript(js);
            }
            File file = FileUtil.writeBytes(((RemoteWebDriver)driver).getScreenshotAs(OutputType.BYTES), new File(pfileDir));

            driver.quit();//退出  ChromeDriver
            saveFileInfo(fileName,filePath,fileExt,file.length(),backId,excuteBackTable,userId);//保存文件表数据
        }catch (Exception e){
            throw new Exception(e);
        }finally {
            if(driver != null)driver.quit();//退出  ChromeDriver
        }

    }


    /**
     * 网易新闻
     * @param url 稿件链接
     * @param accessToken 澎湃新闻token
     * @param comment 评论
     * @param backId 任务处理反馈表id
     * @param excuteBackTable 任务处理反馈表扩展名
     * @param userId 评论用户的userId
     * @throws Exception
     */
    private void publishWangYiNews(String url,String accessToken,String comment,String backId,String excuteBackTable,String userId) throws Exception{
        WebDriver driver = null;

        try {
            driver = SeleniumUtils.getWebDriver(driverPath);
            driver.manage().window().maximize();
            //如果是app端链接，需要转换成pc端链接
            if (url.startsWith("https://c.m.163.com/")){
                getWangyiPcUrl(driver,url);
            }else{
                driver.get(url);
            }

            Cookie cookie = new Cookie("NTES_SESS",accessToken,".163.com","/",new Date(9999,12,30));
            driver.manage().addCookie(cookie);
            driver.navigate().refresh();
            Thread.sleep(3000);
            ((RemoteWebDriver)driver).findElementByCssSelector(".js-cnt-box").sendKeys(comment);
            //获取评论截屏，并把图片保存到服务器，关联当前任务处理反馈表
            fileDir = fileDir.endsWith("/") ? fileDir : fileDir + File.separator;
            String fileExt = ".png";
            String fileName = FileUtils.getFileName(fileExt);
            String filePath = "taskback/" + DateUtil.format(new Date(),"yyyy/MM/dd/");
            String pfileDir = FileUtils.getFileDir(fileDir, filePath+"/"+fileName);

            Long width = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollWidth");
            Long height = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollHeight");
            driver.manage().window().setSize(new Dimension(width.intValue(), height.intValue()));
            Thread.sleep(1000);
            File file = FileUtil.writeBytes(((RemoteWebDriver)driver).getScreenshotAs(OutputType.BYTES), new File(pfileDir));

            ((RemoteWebDriver)driver).findElementByCssSelector(".js-submit-btn").click();//点击发布
            Thread.sleep(2000);
            driver.quit();//退出  ChromeDriver
            saveFileInfo(fileName,filePath,fileExt,file.length(),backId,excuteBackTable,userId);//保存文件表数据
        }catch (Exception e){
            throw new Exception(e);
        }finally {
            if (driver != null)driver.quit();//退出  ChromeDriver
        }

    }


    /**
     * 百度贴吧
     * @param url 稿件链接
     * @param accessToken 认证accessToken
     * @param comment 评论
     * @param backId 任务处理反馈表id
     * @param excuteBackTable 任务处理反馈表扩展名
     * @param userId 评论用户的userId
     * @throws Exception
     */
    private void publishBaiduTieba(String url,String accessToken,String comment,String backId,String excuteBackTable,String userId) throws Exception{
        WebDriver driver = null;
        try {
            driver = SeleniumUtils.getWebDriver(driverPath);
            driver.manage().window().maximize();

            int whIndex = url.indexOf("?");
            if (whIndex>0){
                url = url.substring(0,whIndex);
            }
            driver.get(url);
            Thread.sleep(1000);
            JSONObject jsonObject = JSONObject.parseObject(accessToken);

            Iterator iter = jsonObject.entrySet().iterator();
            while (iter.hasNext()) {
                Map.Entry entry = (Map.Entry) iter.next();
                String keyName =entry.getKey().toString();
                String domain = keyName.equalsIgnoreCase("STOKEN")?".tieba.baidu.com":".baidu.com";
                Cookie cookie = new Cookie(keyName,entry.getValue().toString(),domain,"/",new Date(9999,12,30));
                driver.manage().addCookie(cookie);
            }

            driver.navigate().refresh();
            Thread.sleep(1000);
            ((RemoteWebDriver)driver).findElementById("quick_reply").click();//点击回复
            Thread.sleep(2000);
            String inputJs = "$(\"#ueditor_replace\").append('"+comment+"')";
            ((JavascriptExecutor) driver).executeScript(inputJs);
            Thread.sleep(1000);
            ((RemoteWebDriver)driver).findElementByCssSelector(".poster_submit").click();//点击发布
            Thread.sleep(4000);
            driver.navigate().refresh();//刷新页面避免，获取尾页出现错误
            Thread.sleep(1000);
            String js = "return $(\"#thread_theme_7 ul li\").eq(1).find(\"span\").eq(1).text()";
            Object countPages = ((JavascriptExecutor) driver).executeScript(js);//页数
            if (!countPages.equals("1")){
                driver.get(url +"?pn=" + countPages);//跳转尾页
                Thread.sleep(1000);
            }
            ((RemoteWebDriver)driver).findElementById("quick_reply").click();//跳转到回复
            Thread.sleep(1000);
            //获取评论截屏，并把图片保存到服务器，关联当前任务处理反馈表
            fileDir = fileDir.endsWith("/") ? fileDir : fileDir + File.separator;
            String fileExt = ".png";
            String fileName = FileUtils.getFileName(fileExt);
            String filePath = "taskback/" + DateUtil.format(new Date(),"yyyy/MM/dd/");
            String pfileDir = FileUtils.getFileDir(fileDir, filePath+"/"+fileName);

//            Long width = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollWidth");
//            Long height = (Long) ((RemoteWebDriver)driver).executeScript("return document.documentElement.scrollHeight");
//            driver.manage().window().setSize(new Dimension(width.intValue(), height.intValue()));
//            Thread.sleep(1000);
            File file = FileUtil.writeBytes(((RemoteWebDriver)driver).getScreenshotAs(OutputType.BYTES), new File(pfileDir));

            driver.quit();//退出  ChromeDriver

            saveFileInfo(fileName,filePath,fileExt,file.length(),backId,excuteBackTable,userId);//保存文件表数据
        }catch (Exception e){
            throw new Exception(e);
        }finally {
            if (driver != null)driver.quit();//退出  ChromeDriver
        }

    }


    /**
     * 百度贴吧
     * @param url 稿件链接
     * @param accessToken 认证accessToken
     * @param comment 评论
     * @param backId 任务处理反馈表id
     * @param excuteBackTable 任务处理反馈表扩展名
     * @param userId 评论用户的userId
     * @throws Exception
     */
    private void publishToutiao(String url,String accessToken,String comment,String backId,String excuteBackTable,String userId) throws Exception{
        WebDriver driver = null;
        try {
            driver = SeleniumUtils.getWebDriver(driverPath);
            driver.manage().window().maximize();

            int whIndex = url.indexOf("?");
            if (whIndex>0){
                url = url.substring(0,whIndex);
            }
            driver.get(url);
            Thread.sleep(2500);
            Cookie cookie = new Cookie("sessionid",accessToken,".toutiao.com","/",new Date(9999,12,30));
            driver.manage().addCookie(cookie);

            driver.navigate().refresh();
            Thread.sleep(1500);
            ((RemoteWebDriver)driver).findElementByCssSelector(".comment-textarea").sendKeys(comment);
            ((RemoteWebDriver)driver).findElementByCssSelector(".submit-btn").click();//点击发布
            Thread.sleep(1000);
            //获取评论截屏，并把图片保存到服务器，关联当前任务处理反馈表
            fileDir = fileDir.endsWith("/") ? fileDir : fileDir + File.separator;
            String fileExt = ".png";
            String fileName = FileUtils.getFileName(fileExt);
            String filePath = "taskback/" + DateUtil.format(new Date(),"yyyy/MM/dd/");
            String pfileDir = FileUtils.getFileDir(fileDir, filePath+"/"+fileName);

            File file = FileUtil.writeBytes(((RemoteWebDriver)driver).getScreenshotAs(OutputType.BYTES), new File(pfileDir));

            driver.quit();//退出  ChromeDriver

            saveFileInfo(fileName,filePath,fileExt,file.length(),backId,excuteBackTable,userId);//保存文件表数据
        }catch (Exception e){
            throw new Exception(e);
        }finally {
            if (driver != null)driver.quit();//退出  ChromeDriver
        }

    }

    /**
     * 保存文件表数据
     * @param fileName 文件名(带后缀)
     * @param filePath 文件路径
     * @param fileExt 文件后缀
     * @param fileSize 文件大小
     * @param backId 任务处理反馈表id
     * @param excuteBackTable 任务处理反馈表扩展名
     * @param userId 评论用户的userId
     * @throws Exception
     */
    private void saveFileInfo(String fileName,String filePath,String fileExt,long fileSize,String backId,String excuteBackTable,String userId) throws Exception{
        TaskBackFile fileInfo = new TaskBackFile();
        fileInfo.setId(UUID.randomUUID().toString().replaceAll("-",""));
        fileInfo.setOrigName(fileName);
        fileInfo.setBackId(backId);
        fileInfo.setFileSize(fileSize);
        fileInfo.setFileSource("1");
        fileInfo.setGroupType("picture");
        fileInfo.setFileType("taskBackFile");
        fileInfo.setFileExt(fileExt);
        fileInfo.setExcuteBackTable("rm_task_back_file");
        fileInfo.setCreateBy(userId);
        fileInfo.setCreateTime(new Date());
        fileInfo.setFileName(fileName);
        fileInfo.setFilePath(filePath + fileName);
        fileInfo.setUrl(proxyPass + filePath + fileName);
        fileInfo.setUploadUrl(proxyPass + filePath + fileName);
        taskBackFileDao.insertData(fileInfo);
    }

    private void getWangyiPcUrl(WebDriver driver,String url) throws Exception{
        //https://www.163.com/news/article/H9O7LQC8000189FH.html
        //https://www.163.com/dy/article/H9OAROJK05529X0L.html
        //https://www.163.com/ent/article/H9QB0PL400038FO9.html
        //https://www.163.com/tech/article/H5F92G6N00097U7R.html
        //https://www.163.com/sports/article/H9Q9E6KS00058781.html
        url = url.substring(0,url.indexOf(".html")+5);
        String urlName = url.substring(url.lastIndexOf("/")+1,url.length());

        ArrayList<String> list = new ArrayList<>();
        list.add("https://www.163.com/news/article/"+ urlName);
        list.add("https://www.163.com/dy/article/"+ urlName);
        list.add("https://www.163.com/ent/article/"+ urlName);
        list.add("https://www.163.com/tech/article/"+ urlName);
        list.add("https://www.163.com/sports/article/"+ urlName);
        for (String pcUrl : list){
            try {
                driver.get(pcUrl);
                Thread.sleep(2000);
                ((RemoteWebDriver)driver).findElementByCssSelector(".post_title");//获取标题元素，如果不存在会报异常
                return;//上一步能正常运行说明，driver正常打开页面，可以直接返回driver
            }catch (Exception e){
                log.error("网易新闻APP链接转换PC链接异常，{},{}", url,e);
            }
        }
    }

//    public static void main(String[] args){
//        String url = "https://view.inews.qq.com/a/20220608A01CQD00?uid=137460210&chlid=news_news_top&c_buffer=aid%3D20220608A01CQD00%3Bappver%3D6.8.60%3Bts%3D1654649603426&sign=AAwVlkfZmkfhl4g40drP1isBwNWOGL0XyTnYJgqPwnj6euMapgSDt%2F4HlnICFrq1XsOhZJYwiOY2vxW5Tpq%3D&shareto=wx";
//        int wIndex = url.indexOf("?");
//        String subUrl = url;
//        if (wIndex>0){
//            subUrl = subUrl.substring(0,wIndex);//https://view.inews.qq.com/a/20220608A01CQD00
//            System.out.println("1：" + subUrl);
//        }
//
//        String id= subUrl.substring(subUrl.lastIndexOf("/")+1,subUrl.length());//20220608A01CQD00
//        System.out.println("id：" + id);
//        if (id.length()<=8){
//            System.out.println(id);
//        }
//        String strDate = id.substring(0,8);
//        System.out.println("strDate：" + strDate);
//        url = "https://new.qq.com/omn/" +strDate + "/" + id + ".html";
//        System.out.println(url);
//    }

    public PageResult<TaskBack> listData(Map<String, Object> params) {
        Integer curPage = MapUtils.getInteger(params, "page");
        Integer limit = MapUtils.getInteger(params, "limit");
        String orderField = MapUtils.getString(params, "orderField");
        String orderType = MapUtils.getString(params, "orderType");
        Page<TaskBack> page = new Page(curPage == null ? 0L : (long)curPage, limit == null ? -1L : (long)limit);
        if (StringUtils.isNotBlank(orderField)) {
            page.addOrder(new OrderItem[]{"asc".equalsIgnoreCase(orderType) ? OrderItem.asc(StrUtil.toUnderlineCase(orderField)) : OrderItem.desc(StrUtil.toUnderlineCase(orderField))});
        }

        if (!"createTime".equalsIgnoreCase(orderField)) {
            page.addOrder(new OrderItem[]{OrderItem.desc("create_time")});
        }

        List<TaskBack> list = this.baseMapper.findList(page, params);
        return PageResult.<TaskBack>builder().data(list).code(0).count(page.getTotal()).build();
    }
    
    @Override
    public List<TaskBack> personList(Page<StatisField> page, Map<String, Object> todoParams) {
        return this.baseMapper.personList(page, todoParams);
    }

    @Override
    public List<TaskBack> personListGroupUnitId(Page<StatisField> page, Map<String, Object> todoParams) {
        return this.baseMapper.personListGroupUnitId(page, todoParams);
    }
}
