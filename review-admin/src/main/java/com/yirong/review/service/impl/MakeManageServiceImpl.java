package com.yirong.review.service.impl;


import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.admin.dao.UserRoleDao;
import com.yirong.csp.admin.service.IRBACService;
import com.yirong.csp.common.entity.Role;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.service.IUserService;
import com.yirong.csp.common.service.impl.BaseServiceImpl;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.review.dao.MakeExecuteDao;
import com.yirong.review.dao.MakeManageDao;
import com.yirong.review.dao.TaskFileDao;
import com.yirong.review.entity.*;
import com.yirong.review.service.IMakeBackService;
import com.yirong.review.service.IMakeManageService;
import com.yirong.review.service.ITaskFileService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
public class MakeManageServiceImpl extends BaseServiceImpl<MakeManageDao, MakeManage> implements IMakeManageService {

    @Autowired
    private MakeExecuteDao makeExecuteDao;
    @Autowired
    private TaskFileDao taskFileDao;
    @Autowired
    private IMakeBackService makeBackService;

    @Autowired
    private IUserService userService;
    @Autowired
    private IRBACService rbacService;

    @Autowired
    private UserRoleDao userRoleDao;

    @Override
    public PageResult findMakeManageList(Map<String, Object> params, User user) throws Exception {
        params.put("province",user.getProvince());
        params.put("city",user.getCity());
        params.put("unitId",user.getCompanyId());
        params.put("createBy",user.getId());
        params.put("delFlag",'0');
        Integer curPage = Math.toIntExact(MapUtils.getLong(params, "page"));
        Integer limit = Math.toIntExact(MapUtils.getLong(params, "limit"));

        Page<MakeManage> page = new Page(curPage == null ? 0L : (long)curPage, limit == null ? -1L : (long)limit);
        List<MakeManage> list = this.baseMapper.findMakeManageList(page, params);
//        if (list != null){
//            for(MakeManage makeManage:list){
//
//
//            }
//        }

        String orderField = org.apache.commons.collections.MapUtils.getString(params, "orderField");
        String orderType = org.apache.commons.collections.MapUtils.getString(params, "orderType");


        return PageResult.<MakeManage>builder().data(list).code(0).count(page.getTotal()).build();
    }

    @Transactional
    @Override
    public MakeManage saveOrUpdateMakeManage(MakeManage makeManage, User user, ITaskFileService taskFileService){
        //前端拼接任务要求和分享渠道，用英文逗号隔开，所以后端要把拼接字符串最后一位是逗号去掉

        if (StringUtils.isNotBlank(makeManage.getReportRequireCode())
                && makeManage.getReportRequireCode().endsWith(",")){
            String reportRequireCode = makeManage.getReportRequireCode();
            makeManage.setReportRequireCode(reportRequireCode.substring(0,reportRequireCode.length()-1));
        }
        if (StringUtils.isNotBlank(makeManage.getReportRequireName())
                && makeManage.getReportRequireName().endsWith(",")){
            String reportRequireName = makeManage.getReportRequireName();
            makeManage.setReportRequireName(reportRequireName.substring(0,reportRequireName.length()-1));
        }

        if (StringUtils.isNotBlank(makeManage.getRoleCode())
                && makeManage.getRoleCode().endsWith(",")){
            String roleCode = makeManage.getRoleCode();
            makeManage.setRoleCode(roleCode.substring(0,roleCode.length()-1));
        }
        if (StringUtils.isNotBlank(makeManage.getRoleName())
                && makeManage.getRoleName().endsWith(",")){
            String roleName = makeManage.getRoleName();
            makeManage.setRoleName(roleName.substring(0,roleName.length()-1));
        }

        if (makeManage.getPublishStatus().equals("1")){
            makeManage.setPublishorId(user.getId());
            makeManage.setPublishorName(user.getFullName());
            makeManage.setPublishTime(new Date());
        }

        if(StringUtils.isEmpty(makeManage.getId())){
            makeManage.setUnitId(user.getCompanyId());
            makeManage.setUnitName(user.getCompanyName());
            makeManage.setDeptId(user.getOrgId());
            makeManage.setDeptName(user.getOrgName());
            makeManage.setCity(user.getCity());
            makeManage.setCountry(user.getCountry());
            makeManage.setProvince(user.getProvince());
            makeManage.setCreateBy(user.getId());
            makeManage.setCreateTime(new Date());
            makeManage.setUpdateBy(user.getId());
            makeManage.setUpdateTime(new Date());
            makeManage.setDelFlag("0");//0表示正常，1表示删除
            makeManage.setExecuteStatus("0");
            this.baseMapper.insert(makeManage);
        }else{

            makeManage.setUpdateBy(user.getId());
            makeManage.setUpdateTime(new Date());
            this.baseMapper.updateById(makeManage);

            //先删除执行范围
            UpdateWrapper<MakeExecute> executeUpdateWrapper = new UpdateWrapper<MakeExecute>();
            executeUpdateWrapper.eq("make_id",makeManage.getId());
            makeExecuteDao.delete(executeUpdateWrapper);

            if (makeManage.getPublishStatus().equals("1")){//任务发布需要生成任务反馈表，用于统计用户是否执行反馈
                makeBackService.deleteDataByMakeId(makeManage.getId());
            }
        }

        String makeId = makeManage.getId();
        if(makeManage.getRemoveFiles()!=null && makeManage.getRemoveFiles().size()>0){
            List<String> remoFileArr = makeManage.getRemoveFiles();
            for(String removeFileId : remoFileArr){
                taskFileService.deleteFile(removeFileId);
            }
        }
        //保存文件关系
        if (makeManage.getTaskFiles() != null && makeManage.getTaskFiles().size() > 0) {
            for (int i = 0; i < makeManage.getTaskFiles().size(); i++) {
                TaskFile fileInfo = makeManage.getTaskFiles().get(i);
                if (null != fileInfo) {
                    fileInfo.setTaskId(makeId);
                    fileInfo.setGroupType(makeManage.getUploadType().get(i));
                    taskFileDao.updateById(fileInfo);

                }
            }
        }

        //关联执行范围
        if(makeManage.getMakeExecutes() != null && makeManage.getMakeExecutes().size() > 0){

           for(MakeExecute makeExecute : makeManage.getMakeExecutes()){
               makeExecute.setMakeId(makeId);
               makeExecuteDao.insert(makeExecute);

               if (makeManage.getPublishStatus().equals("1")) {//任务发布需要生成任务反馈表，用于统计用户是否执行反馈
                   if (makeExecute.getExcuteType().equals("0")){//执行范围0人员 1单位 2角色
                       User user1 = userService.getById(makeExecute.getGroupId());
                       user1 = makeBackService.getUserInfoById(user1);
                       MakeBack makeBack = makeBackService.getSaveMakeBack(makeManage,user1,makeExecute.getId());
                       makeBackService.save(makeBack);
                   }else if (makeExecute.getExcuteType().equals("1")){
                       //根据单位id查询单位下的所有人员，并根据roleCode刷选
                       Map<String, Object> params = new HashMap<>();
                       params.put("page",1L);
                       params.put("limit",10000L);
                       params.put("orgId",makeExecute.getGroupId());
                       List<User> backUsers = userService.findUsers(params).getData();

                       for(User user1: backUsers){
                           user1 = userService.getById(user1.getId());
                           MakeBack makeBack = makeBackService.getSaveMakeBack(makeManage,user1,makeExecute.getId());
                           makeBackService.save(makeBack);
                       }
                   }else{//按角色类型
                       //根据单位id查询单位下的所有人员，并根据roleCode刷选
                       Map<String, Object> params = new HashMap<>();
                       params.put("page",1L);
                       params.put("limit",10000L);
                       params.put("orgId",makeExecute.getUnitId());
                       List<User> backUsers = userService.findUsers(params).getData();

                       String roleCode = makeExecute.getGroupId();
                       for(User user1: backUsers){
                           List<Role> roles =  user1.getRoles();
                           user1 = makeBackService.getUserInfoById(user1);
                           for(Role role: roles){
                               if (roleCode.indexOf(role.getRoleCode())>=0){
                                   MakeBack makeBack = makeBackService.getSaveMakeBack(makeManage,user1,makeExecute.getId());

                                   makeBackService.save(makeBack);
                                   break;
                               }
                           }
                       }
                   }
               }
           }


        }

        return makeManage;
    }


    @Override
    public PageResult findMakeExecuteBackList(Map<String, Object> params, User user) throws Exception {
        params.put("delFlag",'0');
        params.put("publishStatus",'1');
        long curPage = MapUtils.getLong(params, "page");
        long limit = MapUtils.getLong(params, "limit");

        List groupIdList = new ArrayList();
        if (StringUtils.isNotBlank(user.getProvince()))groupIdList.add(user.getProvince());
        if (StringUtils.isNotBlank(user.getCity()))groupIdList.add(user.getCity());
        if (StringUtils.isNotBlank(user.getCountry()))groupIdList.add(user.getCountry());
        if (StringUtils.isNotBlank(user.getCompanyId()))groupIdList.add(user.getCompanyId());
        if (StringUtils.isNotBlank(user.getOrgId()))groupIdList.add(user.getOrgId());
        if (StringUtils.isNotBlank(user.getId()))groupIdList.add(user.getId());

        if (groupIdList.size()>0)params.put("groupIdList",groupIdList.toArray());

        Page<MakeManage> page = new Page<>(curPage, limit);
        List<MakeManage> list = this.baseMapper.findMakeExecuteBackList(page, params);
        return PageResult.<MakeManage>builder().data(list).code(0).count(page.getTotal()).build();
    }

    public PageResult<MakeManage> listData(Map<String, Object> params) {
        Integer curPage = org.apache.commons.collections.MapUtils.getInteger(params, "page");
        Integer limit = org.apache.commons.collections.MapUtils.getInteger(params, "limit");
        String orderField = org.apache.commons.collections.MapUtils.getString(params, "orderField");
        String orderType = org.apache.commons.collections.MapUtils.getString(params, "orderType");
        Page<MakeManage> page = new Page(curPage == null ? 0L : (long)curPage, limit == null ? -1L : (long)limit);
        if (StringUtils.isNotBlank(orderField)) {
            page.addOrder(new OrderItem[]{"asc".equalsIgnoreCase(orderType) ? OrderItem.asc(StrUtil.toUnderlineCase(orderField)) : OrderItem.desc(StrUtil.toUnderlineCase(orderField))});
        }

        if (!"createTime".equalsIgnoreCase(orderField)) {
            page.addOrder(new OrderItem[]{OrderItem.desc("create_time")});
        }

        List<MakeManage> list = this.baseMapper.findMakeManageList(page, params);
        return PageResult.<MakeManage>builder().data(list).code(0).count(page.getTotal()).build();
    }

}
