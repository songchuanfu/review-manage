package com.yirong.review.service.impl;


import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.admin.dao.DictItemDao;
import com.yirong.csp.admin.dao.OrgnizationDao;
import com.yirong.csp.admin.entity.DictItem;
import com.yirong.csp.admin.service.IOrgnizationService;
import com.yirong.csp.admin.vo.OrgnizationVo;
import com.yirong.csp.common.entity.Orgnization;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.service.AbstractAdminService;
import com.yirong.csp.common.service.IUserService;
import com.yirong.csp.common.service.impl.BaseServiceImpl;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.user.UserVo;
import com.yirong.review.dao.TaskBackDao;
import com.yirong.review.dao.TaskExecuteDao;
import com.yirong.review.dao.TaskFileDao;
import com.yirong.review.entity.StatisField;
import com.yirong.review.entity.TaskExecute;
import com.yirong.review.entity.TaskFile;
import com.yirong.review.entity.TaskManage;
import com.yirong.review.dao.TaskManageDao;
import com.yirong.review.entity.vo.ReviewOrgVo;
import com.yirong.review.service.IKafkaService;
import com.yirong.review.service.ITaskFileService;
import com.yirong.review.service.ITaskManageService;
import com.yirong.review.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ArrayBlockingQueue;

@Slf4j
@Service
public class TaskManageServiceImpl extends BaseServiceImpl<TaskManageDao, TaskManage> implements ITaskManageService {

    @Autowired
    private TaskExecuteDao taskExecuteDao;
    @Autowired
    private TaskFileDao taskFileDao;
    @Autowired
    private TaskBackDao taskBackDao;
    @Autowired
    private IKafkaService kafkaService;
    @Autowired
    private OrgnizationDao orgnizationDao;
    @Autowired
    private IUserService userService;

    @Autowired
    private DictItemDao dictItemDao;

    @Value("${review.taskExecuteBack.count}")
    private Integer taskExecuteBackCount; //任务反馈表最大数据量(单位：万)，用于新增任务发布时，判断当前任务反馈表是否达到该配置值，达到则新建表


    @Override
    public PageResult findTaskManageList(Map<String, Object> params, User user) throws Exception {
        params.put("province",user.getProvince());
        params.put("city",user.getCity());
        params.put("unitId",user.getCompanyId());
        params.put("delFlag",'0');
        params.put("createBy",user.getId());
        long curPage = MapUtils.getLong(params, "page");
        long limit = MapUtils.getLong(params, "limit");

        Page<TaskManage> page = new Page<>(curPage, limit);
        List<TaskManage> list = this.baseMapper.findTaskManageList(page, params);
//        if (list != null){
//            for(TaskManage taskManage:list){
//
//
//            }
//        }

        return PageResult.<TaskManage>builder().data(list).code(0).count(page.getTotal()).build();
    }

    @Override
    public PageResult getTotalGroupByUnitId(Map<String, Object> params) throws Exception {
        long curPage = MapUtils.getLong(params, "page");
        long limit = MapUtils.getLong(params, "limit");

        String unitId = MapUtils.getString(params,"unitId");
        params.put("unitId", StringUtil.isNotNullOrEmpty(unitId)?unitId.split(","):"");
        Page<StatisField> page = new Page<>(curPage, limit);
        List<StatisField> list = this.baseMapper.getTotalGroupByUnitId(page, params);
        return PageResult.<StatisField>builder().data(list).code(0).count(page.getTotal()).build();
    }

    @Override
    public PageResult getTotalGroupByUserId(Map<String, Object> params) throws Exception {
        long curPage = MapUtils.getLong(params, "page");
        long limit = MapUtils.getLong(params, "limit");

        String unitId = MapUtils.getString(params,"unitId");
        params.put("unitId", StringUtil.isNotNullOrEmpty(unitId)?unitId.split(","):"");
        Page<StatisField> page = new Page<>(curPage, limit);
        List<StatisField> list = this.baseMapper.getTotalGroupByUserId(page, params);
        return PageResult.<StatisField>builder().data(list).code(0).count(page.getTotal()).build();
    }

    @Override
    public List<StatisField> getRwqkGroupByExecuteStatus() throws Exception {
        List<StatisField> list = this.baseMapper.getRwqkGroupByExecuteStatus();
        if (!list.isEmpty()){
            DecimalFormat df = new DecimalFormat("0.00");
            int total = 0;
            for(StatisField field : list){//遍历计算总数
               total += field.getRwqkNum();

            }

            for(StatisField field : list){//遍历计算百分比
                float num = total == 0? 0:(float)field.getRwqkNum()/total*100;
                field.setRwqkRate(num == 0 ? 0+"%" :df.format(num)+"%");//完成率
            }
        }

        return list;
    }

    @Transactional
    @Override
    public TaskManage saveOrUpdateTaskManage(TaskManage taskManage, User user, ITaskFileService taskFileService){
        //this.baseMapper.createExcuteBackTable("rm_task_back_file_1","rm_task_execute_back_1");

        //前端拼接任务要求和分享渠道，用英文逗号隔开，所以后端要把拼接字符串最后一位是逗号去掉
        if (StringUtils.isNotBlank(taskManage.getDemandCode())
             && taskManage.getDemandCode().endsWith(",")){
            String demandCode = taskManage.getDemandCode();
            taskManage.setDemandCode(demandCode.substring(0,demandCode.length()-1));
        }
        if (StringUtils.isNotBlank(taskManage.getDemandName())
                && taskManage.getDemandName().endsWith(",")){
            String demandName = taskManage.getDemandName();
            taskManage.setDemandName(demandName.substring(0,demandName.length()-1));
        }

        if (StringUtils.isNotBlank(taskManage.getShareChannelCode())
                && taskManage.getShareChannelCode().endsWith(",")){
            String shareChannelCode = taskManage.getShareChannelCode();
            taskManage.setShareChannelCode(shareChannelCode.substring(0,shareChannelCode.length()-1));
        }
        if (StringUtils.isNotBlank(taskManage.getShareChannelName())
                && taskManage.getShareChannelName().endsWith(",")){
            String shareChannelName = taskManage.getShareChannelName();
            taskManage.setShareChannelName(shareChannelName.substring(0,shareChannelName.length()-1));
        }

        if (StringUtils.isNotBlank(taskManage.getRoleCode())
                && taskManage.getRoleCode().endsWith(",")){
            String roleCode = taskManage.getRoleCode();
            taskManage.setRoleCode(roleCode.substring(0,roleCode.length()-1));
        }

        if (StringUtils.isNotBlank(taskManage.getRoleName())
                && taskManage.getRoleName().endsWith(",")){
            String roleName = taskManage.getRoleName();
            taskManage.setRoleName(roleName.substring(0,roleName.length()-1));
        }

        if (taskManage.getPublishStatus().equals("1")){
            taskManage.setPublishorId(user.getId());
            taskManage.setPublishorName(user.getFullName());
            taskManage.setPublishTime(new Date());
        }
        if(StringUtils.isEmpty(taskManage.getId())){
            //新增任务发布需要重新计算任务办理反馈表，因为任务办理反馈表数据量大，需要分表
            /*String datetime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddhhmmss"));
            TaskManage lastTaskManage = this.baseMapper.findNewTask();
            if (lastTaskManage == null){
                // 创建分表
                this.baseMapper.createExcuteBackTable("rm_task_back_file_" + datetime,"rm_task_execute_back_" + datetime);
                taskManage.setExcuteBackTable(datetime);
            }else{
                //执行反馈表名
                String excuteBackTable = lastTaskManage.getExcuteBackTable();
                String backTableName = "rm_task_execute_back";
                if(StringUtils.isNotBlank(excuteBackTable)){
                    backTableName = "rm_task_execute_back_"+excuteBackTable;
                }
                Integer curExecuteBackCount = taskBackDao.getExecuteBackCount(backTableName);
                if(curExecuteBackCount >=taskExecuteBackCount*10000){
                    this.baseMapper.createExcuteBackTable("rm_task_back_file_" + datetime,"rm_task_execute_back_" + datetime);
                    excuteBackTable = datetime;
                }
                taskManage.setExcuteBackTable(excuteBackTable);
            }*/

            taskManage.setUnitId(user.getCompanyId());
            taskManage.setUnitName(user.getCompanyName());
            taskManage.setDeptId(user.getOrgId());
            taskManage.setDeptName(user.getOrgName());
            taskManage.setCity(user.getCity());
            taskManage.setCountry(user.getCountry());
            taskManage.setProvince(user.getProvince());
            taskManage.setCreateBy(user.getId());
            taskManage.setCreateTime(new Date());
            taskManage.setUpdateBy(user.getId());
            taskManage.setUpdateTime(new Date());
            taskManage.setDelFlag("0");//0表示正常，1表示删除
            taskManage.setExecuteStatus("0");
            this.baseMapper.insert(taskManage);
        }else{
            taskManage.setUpdateBy(user.getId());
            taskManage.setUpdateTime(new Date());
            this.baseMapper.updateById(taskManage);

            //从更新前的数据加载出分表数据串
            TaskManage oldTaskManage = this.baseMapper.selectById(taskManage.getId());
            taskManage.setExcuteBackTable(oldTaskManage.getExcuteBackTable());
            taskManage.setExecuteStatus(oldTaskManage.getExecuteStatus());

            //先删除执行范围
            UpdateWrapper<TaskExecute> executeUpdateWrapper = new UpdateWrapper<TaskExecute>();
            executeUpdateWrapper.eq("task_id",taskManage.getId());
            taskExecuteDao.delete(executeUpdateWrapper);
            //改为在消费者删除ES数据
//            if (taskManage.getPublishStatus().equals("1")){//任务发布需要生成任务反馈表，用于统计用户是否执行反馈
//                Map map = new HashMap();
//                map.put("type","delTaskBack");
//                map.put("taskId",taskManage.getId());
//                kafkaService.sendMsg(null,map);
//            }

        }

        String taskId = taskManage.getId();
        if(taskManage.getRemoveFiles()!=null && taskManage.getRemoveFiles().size()>0){
            List<String> remoFileArr = taskManage.getRemoveFiles();
            for(String removeFileId : remoFileArr){
                taskFileService.deleteFile(removeFileId);
            }
        }
        //保存文件关系
        if (taskManage.getTaskFiles() != null && taskManage.getTaskFiles().size() > 0) {
            for (int i = 0; i < taskManage.getTaskFiles().size(); i++) {
                TaskFile fileInfo = taskManage.getTaskFiles().get(i);
                if (null != fileInfo) {
                    fileInfo.setTaskId(taskId);
                    fileInfo.setGroupType(taskManage.getUploadType().get(i));
                    taskFileDao.updateById(fileInfo);
                }
            }
        }

        //关联执行范围
        if ("0".equals(taskManage.getOrganizeType())){
            //按单位
            if(taskManage.getTaskExecutes() != null && taskManage.getTaskExecutes().size() > 0){
                List<TaskExecute> list = new ArrayList<>();
                for(TaskExecute taskExecute : taskManage.getTaskExecutes()){
                    taskExecute.setTaskId(taskId);
                    if (StringUtils.isBlank(taskExecute.getUnitId())
                            && "1".equals(taskExecute.getExcuteType())){
                        taskExecute.setUnitId(taskExecute.getGroupId());
                        taskExecute.setUnitName(taskExecute.getGroupName());
                    }
                    taskExecuteDao.insert(taskExecute);
                    list.add(taskExecute);
                }
                taskManage.setTaskExecutes(list);
//                if (taskManage.getPublishStatus().equals("1")) {//任务发布需要生成任务反馈表，用于统计用户是否执行反馈
//                    Map map = new HashMap();
//                    map.put("type","addTaskBack");
//                    map.put("taskExecuteList",list);
//                    map.put("taskManage",taskManage);
//                    kafkaService.sendMsg(null,map);
//                }
            }
        }else{
            //按角色类型，需要把所有单位都保存到执行范围表
            String[] roleCodeArr = taskManage.getRoleCode().split(",");
            String[] roleNameArr = taskManage.getRoleName().split(",");
            List<Object> orglist =  this.orgUserTreeDataByNode(user.getCompanyId(),"",false);

            List<TaskExecute> list = new ArrayList<>();
            for(int i= 0; i<roleCodeArr.length;i++){
                for (Object object : orglist){
                    TaskExecute taskExecute = new TaskExecute();
                    taskExecute.setTaskId(taskId);
                    taskExecute.setGroupId(roleCodeArr[i]);
                    taskExecute.setGroupName(roleNameArr[i]);
                    taskExecute.setExcuteType("2");

                    OrgnizationVo orgnizationVo = (OrgnizationVo)object;
                    taskExecute.setUnitId(orgnizationVo.getCompanyId());
                    taskExecute.setUnitName(orgnizationVo.getCompanyName());
                    taskExecute.setGroupAllId(orgnizationVo.getCompanyId() + "," + roleCodeArr[i]);
                    taskExecuteDao.insert(taskExecute);
                    list.add(taskExecute);
                    taskManage.setTaskExecutes(list);
                }
            }
//            if (taskManage.getPublishStatus().equals("1") && list.size()>0) {//任务发布需要生成任务反馈表，用于统计用户是否执行反馈
//                Map map = new HashMap();
//                map.put("type","addTaskBack");
//                map.put("taskExecuteList",list);
//                map.put("taskManage",taskManage);
//                kafkaService.sendMsg(null,map);
//            }
        }

        return taskManage;
    }


    @Override
    public PageResult findTaskExecuteBackList(Map<String, Object> params, User user) throws Exception {
//        params.put("province",user.getProvince());
//        params.put("city",user.getCity());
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

        Page<TaskManage> page = new Page<>(curPage, limit);
        List<TaskManage> list = this.baseMapper.findTaskExecuteBackList(page, params);
        return PageResult.<TaskManage>builder().data(list).code(0).count(page.getTotal()).build();
    }


    @Override
    public List<Object> orgUserTreeDataByNode(String id,String roleCode,boolean isUser) {
        if (com.yirong.csp.common.utils.StringUtils.isEmpty(id)) {
            id = "-1";
        }

        List<Object> list = new ArrayList();
        QueryWrapper<Orgnization> queryWrapper = new QueryWrapper();
        queryWrapper.eq("pid", id);
        queryWrapper.orderByAsc("sort");
        List<Orgnization> orgnizations = orgnizationDao.selectList(queryWrapper);

        String[] roleCodes = {};
        if (com.yirong.csp.common.utils.StringUtils.isNotBlank(roleCode)){//过滤rolecode
            if(roleCode.endsWith(",")){
                roleCode = roleCode.substring(0,roleCode.length()-1);
            }
            roleCodes = roleCode.split(",");

        }else{
//            roleCodes = {"sgcccjwpy","sgcczjwpy","sgccgjwpy"};
            List<DictItem> dictItemList = dictItemDao.getItemsByDictKey("taskRoleConfig");
            List<String> rolelist = new ArrayList();
            if (!dictItemList.isEmpty()){
                for(DictItem dictItem : dictItemList){
                    rolelist.add(dictItem.getItemKey());
                }
            }
            roleCodes = rolelist.toArray(new String[0]);
        }

        for (Orgnization orgnization:orgnizations){
            ReviewOrgVo vo = new ReviewOrgVo();
            BeanUtils.copyProperties(orgnization, vo);
            if (isUser){
//                    Integer count = orgnizationDao.selectCount((Wrapper)(new QueryWrapper()).eq("pid", orgnization.getId()));
                List<UserVo> users = this.baseMapper.selectByOrgId(orgnization.getId(),roleCodes);
//                    if (count <= 0 && users.size() <= 0) {
//                        vo.setIsFolder(false);
//                    } else {
//                        vo.setIsFolder(true);
//                    }
                vo.setCount(users.size());
            }
            list.add(vo);
        };
        if (isUser){
            List<UserVo> users = this.baseMapper.selectByOrgId(id,roleCodes);
            users.forEach((user) -> {
                list.add(user);
            });

        }

        return list;
    }

    @Override
    public List<Object> userCountByRoleCode(String orgId) {
        if (com.yirong.csp.common.utils.StringUtils.isEmpty(orgId)) {
            orgId = "-1";
        }

        List<Orgnization> orgnizations = orgnizationDao.selectList((Wrapper)(new QueryWrapper()).eq("pid", orgId));
        //根据现有业务要求，组织机构只有两级，如网信办---各网省公司/其他国企单位/网信办部门---人员
        //如果orgnizations加载出有数据，说明当前账号是网信办的账号，网信办是最高级单位，所以this.baseMapper.selectCountGroupByRole不传入参数orgId
        if(!orgnizations.isEmpty()){
            orgId ="";
        }
//        List<String> orgList = new ArrayList<>();
//        for (Orgnization orgnization:orgnizations){
//            orgList.add(orgnization.getId());
//        }
//        orgList.add(orgId);

        List<Object> list = new ArrayList();
        List<DictItem> dictItemList = dictItemDao.getItemsByDictKey("taskRoleConfig");
        List<String> rolelist = new ArrayList();
        if (!dictItemList.isEmpty()){
            for(DictItem dictItem : dictItemList){
                rolelist.add(dictItem.getItemKey());
                ReviewOrgVo vo = new ReviewOrgVo();
                vo.setCode(dictItem.getItemKey());
                vo.setName(dictItem.getItemValue());
                vo.setCount(0);
                list.add(vo);//初始化角色类型数据，避免下面加载数据量为零的情况下，不显示角色编号和名称
            }
            String[] roleCodes = rolelist.toArray(new String[0]);
//            String[] orgIds = orgList.toArray(new String[0]);
            List<ReviewOrgVo> users = this.baseMapper.selectCountGroupByRole(orgId,roleCodes);
            for (Object obj: list){
                ReviewOrgVo reviewOrgVo = (ReviewOrgVo)obj;
                for (ReviewOrgVo countvo: users) {
                    if (reviewOrgVo.getCode().equals(countvo.getCode())){
                        reviewOrgVo.setCount(countvo.getCount());
                        break;
                    }
                }
            }
        }

        return list;
    }
}
