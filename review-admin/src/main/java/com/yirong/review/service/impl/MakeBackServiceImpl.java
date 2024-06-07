package com.yirong.review.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.admin.dao.OrgnizationDao;
import com.yirong.csp.admin.dao.UserRoleDao;
import com.yirong.csp.admin.service.IRBACService;
import com.yirong.csp.common.entity.Orgnization;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.exception.BusinessException;
import com.yirong.csp.common.service.IUserService;
import com.yirong.csp.common.service.impl.BaseServiceImpl;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.dao.MakeBackDao;
import com.yirong.review.dao.MakeManageDao;
import com.yirong.review.dao.TaskFileDao;
import com.yirong.review.entity.*;
import com.yirong.review.es.model.EsArticleData;
import com.yirong.review.es.service.IEsService;
import com.yirong.review.service.IMakeBackService;
import com.yirong.review.service.IUserPointsService;
import com.yirong.review.util.ChannelCodeUrlUtils;
import com.yirong.review.util.StringUtil;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;


@Service
public class MakeBackServiceImpl extends BaseServiceImpl<MakeBackDao, MakeBack> implements IMakeBackService {
    @Autowired
    private TaskFileDao taskFileDao;
    @Autowired
    private IEsService esService;
    @Autowired
    private OrgnizationDao orgnizationDao;
    @Autowired
    private IUserService userService;
    @Autowired
    private MakeManageDao makeManageDao;

    @Autowired
    private IRBACService rbacService;

    @Autowired
    private UserRoleDao userRoleDao;
    @Autowired
    private IUserPointsService userPointsService;

    @Override
    public PageResult findMakeBackList(Map<String, Object> params, User user) throws Exception {

        params.put("userId",user.getId());
        long curPage = MapUtils.getLong(params, "page");
        long limit = MapUtils.getLong(params, "limit");

        Page<MakeManage> page = new Page<>(curPage, limit);
        List<MakeManage> list=this.baseMapper.findMakeBackList(page, params);
//        if(params.get("scoreFlag").equals("0")){//查询未评分且积分还没有被兑换的
//            list = this.baseMapper.findMakeBackListNojudge(page, params);
//        }else{//查询已经评分
//             list = this.baseMapper.findMakeBackList(page, params);
//
//        }
        return PageResult.<MakeManage>builder().data(list).code(0).count(page.getTotal()).build();
    }

    @Override
    public PageResult getCountGroupByUnitId(Map<String, Object> params) throws Exception {
        long curPage = MapUtils.getLong(params, "page");
        long limit = MapUtils.getLong(params, "limit");

        Page<MakeBack> page = new Page<>(curPage, limit);
        List<MakeBack> list = this.baseMapper.getCountGroupByUnitId(page, params);
        return PageResult.<MakeBack>builder().data(list).code(0).count(page.getTotal()).build();
    }

    @Override
    public MakeBack selectByMakeAndUserId(String makeid, String userid) {
        return this.baseMapper.selectByMakeAndUserId(makeid,userid);
    }

    @Override
    public List<MakeBack> selectByMakeId(Page<MakeBack> page, Map<String, Object> params) {
        return this.baseMapper.selectByMakeId(page,params);
    }

    @Override
    public List<StatisField> getMakeGroupByUnitId(Map<String, Object> params) throws Exception {
        return this.baseMapper.getMakeGroupByUnitId(params);
    }

    @Override
    public List<StatisField> getMakeGroupByUserId(Map<String, Object> params) throws Exception {
        return this.baseMapper.getMakeGroupByUserId(params);
    }

    @Override
    public List<MakeBack> getBackCountByMakeId(String makeId) {
        return this.baseMapper.getBackCountByMakeId(makeId);
    }




    @Transactional
    @Override
    public Result saveOrUpdateBack(MakeBack makeBack, User user) {

        //获取任务链接
        String url = makeBack.getTaskUrl();
        //根据任务链接获取渠道编号
        String channelCode = ChannelCodeUrlUtils.getChannelCodeByUrl(url);
        if(StringUtil.isNullOrEmpty(channelCode)){
            log.error("任务链接解析失败，请检查任务链接是否正确，taskId=" + makeBack.getId());
            throw new BusinessException("任务链接解析失败，请检查任务链接是否正确");
        }

        if (makeBack.getScore() == null){
            makeBack.setScore(5);
            makeBack.setScoreFlag("0"); //手动完成评分
        }

        if(StringUtils.isEmpty(makeBack.getId())){
            makeBack.setId(UUID.randomUUID().toString().replaceAll("-",""));
            makeBack.setUnitId(user.getCompanyId());
            makeBack.setUnitName(user.getCompanyName());
            makeBack.setUserId(user.getId());
            makeBack.setUserName(user.getFullName());
            makeBack.setDeptId(user.getOrgId());
            makeBack.setDeptName(user.getOrgName());
            makeBack.setCity(user.getCity());
            makeBack.setCountry(user.getCountry());
            makeBack.setProvince(user.getProvince());
            makeBack.setCreateBy(user.getId());
            makeBack.setCreateTime(new Date());
            makeBack.setUpdateBy(user.getId());
            makeBack.setUpdateTime(new Date());
            this.baseMapper.insert(makeBack);

        }else{
            makeBack.setUpdateBy(user.getId());
            makeBack.setUpdateTime(new Date());
            //保存评分不变更CreateTime
            if (!"1".equals(makeBack.getScoreFlag()) && makeBack.getCreateBy() == null){
                makeBack.setCreateTime(new Date());
                makeBack.setCreateBy(user.getId());
            }
            this.baseMapper.updateById(makeBack);

            //判断该任务是否已完全完成
            if (!"1".equals(makeBack.getScoreFlag())){
                String makeId = makeBack.getMakeId();
                QueryWrapper<MakeBack> queryWrapper = new QueryWrapper<>();
                //taskBack.getTaskId(),"0"
                queryWrapper.eq("make_id",makeId);
                queryWrapper.eq("back_status","0");
                int todoNum = this.baseMapper.selectCount(queryWrapper);
                if (todoNum ==0){
                    UpdateWrapper<MakeManage> updateWrapper = new UpdateWrapper<>();
                    updateWrapper.eq("id",makeId);
                    updateWrapper.set("execute_status","2");//已完成
                    makeManageDao.update(null,updateWrapper);
                }else{
                    UpdateWrapper<MakeManage> updateWrapper = new UpdateWrapper<>();
                    updateWrapper.eq("id",makeId);
                    updateWrapper.set("execute_status","1");//未完成
                    makeManageDao.update(null,updateWrapper);
                }
            }
        }

        if(makeBack.getRemoveFiles()!=null && makeBack.getRemoveFiles().size()>0){
            List<String> remoFileArr = makeBack.getRemoveFiles();
            for(String removeFileId : remoFileArr){
                taskFileDao.deleteById(removeFileId);
            }
        }
        //保存文件关系
        if (makeBack.getTaskFiles() != null && makeBack.getTaskFiles().size() > 0) {
            for (int i = 0; i < makeBack.getTaskFiles().size(); i++) {
                TaskFile fileInfo = makeBack.getTaskFiles().get(i);
                if (null != fileInfo) {
                    fileInfo.setTaskId(makeBack.getId());
                    fileInfo.setGroupType(makeBack.getUploadType().get(i));
                    fileInfo.setUpdateTime(new Date());
                    taskFileDao.updateById(fileInfo);
                }
            }
        }

        // 完成任务，增加积分
        UserPoints userPoints = new UserPoints();
        userPoints.setUserId(this.baseMapper.selectById(makeBack.getId()).getUserId());
        userPoints.setJfNum(makeBack.getScore());
        userPoints.setKind("成果上报");
        userPoints.setTaskId(makeBack.getId());
        userPointsService.deleteByTaskId(userPoints.getTaskId(), userPoints.getUserId());

        userPoints.setRemark("完成任务，增加积分");
        userPoints.setCreateTime(new Date());
        userPoints.setCreateBy(user.getId());
        userPointsService.saveOrUpdateUserPoints(userPoints);

        return new Result();
    }

    @Override
    public int deleteDataByMakeId(String makeId) {
        return this.baseMapper.deleteDataByMakeId(makeId);
    }

    @Transactional
    @Override
    public void saveBackEs(List<MakeExecute> makeExecuteList,MakeManage makeManage) {
//        try {
//            //1、先保存数据库
//            if (makeExecuteList == null ){
//                log.error("执行范围列表makeExecuteList为空");
//                return;
//            }
//
//            if (makeManage == null){
//                log.error("任务发布实体makeManage为空");
//                return;
//            }
//
//            List<EsArticleData> esList = new ArrayList<>();
//            for (MakeExecute makeExecute: makeExecuteList){
//                if (makeExecute.getExcuteType().equals("0")){//执行范围0人员 1单位 2角色
//                    User user = userService.getById(makeExecute.getGroupId());
//                    user = getUserInfoById(user);
//                    MakeBack makeBack = getSaveMakeBack(makeManage,user,makeExecute.getId());
//                    this.baseMapper.insert(makeBack);
//
//                    //ES保存数据封装
//                    esList.add(getESsaveData(makeBack,makeManage));
//                }else{
//                    //根据单位id查询单位下的所有人员，并根据roleCode刷选
//                    Map<String, Object> params = new HashMap<>();
//                    params.put("page",1L);
//                    params.put("limit",10000L);
//                    params.put("orgId",makeExecute.getGroupId());
//                    List<User> backUsers = userService.findUsers(params).getData();
//
//                    String roleCode = makeManage.getRoleCode();
//                    for(User user1: backUsers){
//                        List<Role> roles =  user1.getRoles();
//                        user1 = getUserInfoById(user1);
//                        if (StringUtils.isBlank(roleCode)){
//                            MakeBack makeBack = getSaveMakeBack(makeManage,user1,makeExecute.getId());
//                            this.baseMapper.insert(makeBack);
//                            //ES保存数据封装
//                            esList.add(getESsaveData(makeBack,makeManage));
//                            break;
//                        }
//                        for(Role role: roles){
//                            if (roleCode.indexOf(role.getRoleCode())>=0){
//                                MakeBack makeBack = getSaveMakeBack(makeManage,user1,makeExecute.getId());
//
//                                this.baseMapper.insert(makeBack);
//                                //ES保存数据封装
//                                esList.add(getESsaveData(makeBack,makeManage));
//                                break;
//                            }
//                        }
//                    }
//                }
//            }
//
//            //2、再保存ES
//            if (!esList.isEmpty()){
//                esService.addBatch(esList);
////                esService.add(esList.get(0));
//            }else{
//                log.error("ES保存数据为空");
//            }
//        }catch (Exception e){
//            log.error("保存数据库ES异常",e);
//        }
    }

    @Override
    public MakeBack getSaveMakeBack(MakeManage makeManage,User user,String makeExecuteId){
        MakeBack makeBack = new MakeBack();
        makeBack.setId(UUID.randomUUID().toString().replaceAll("-",""));
        makeBack.setMakeId(makeManage.getId());
        makeBack.setExecuteId(makeExecuteId);
        makeBack.setBackStatus("0");
//        makeBack.setCreateTime(new Date());
        makeBack.setUserId(user.getId());
        makeBack.setUserName(user.getFullName());
//        makeBack.setCreateBy(user.getId());
        makeBack.setProvince(user.getProvince());
        makeBack.setCity(user.getCity());
        makeBack.setCountry(user.getCountry());
        makeBack.setUnitId(user.getCompanyId());
        makeBack.setUnitName(user.getCompanyName());
        makeBack.setDeptId(user.getOrgId());
        makeBack.setDeptName(user.getOrgName());

        return makeBack;
    }

    private EsArticleData getESsaveData(MakeBack makeBack,MakeManage makeManage){
        EsArticleData esEntity = new EsArticleData();
//        esEntity.setId(makeBack.getId());
//        esEntity.setMakeId(makeManage.getId());
//        esEntity.setExecuteId(makeBack.getExecuteId());
//        esEntity.setUserId(makeBack.getUserId());
//        esEntity.setUserName(makeBack.getUserName());
//        esEntity.setUnitId(makeBack.getUnitId());
//        /**
//         * 执行人单位名称
//         */
//        esEntity.setUnitName(makeBack.getUnitName());
//        /**
//         * 执行人部门id
//         */
//        esEntity.setDeptId(makeBack.getDeptId());
//        /**
//         * 执行人部门名称
//         */
//        esEntity.setDeptName(makeBack.getDeptName());
//        /**
//         * 执行人所属省公司
//         */
//        esEntity.setProvince(makeBack.getProvince());
//        /**
//         * 执行人所属市公司
//         */
//        esEntity.setCity(makeBack.getCity());
//        /**
//         * 执行人所属县公司
//         */
//        esEntity.setCountry(makeBack.getCountry());
//        /**
//         * 执行人评论
//         */
//        esEntity.setCommentTxt(makeBack.getCommentTxt());
//        /**
//         * 执行人id
//         */
//        esEntity.setCreateBy(makeBack.getCreateBy());
//        /**
//         * 执行时间
//         */
//        esEntity.setCreateTime(makeBack.getCreateTime()==null? null:DateUtils.formatDate(makeBack.getCreateTime(),"yyyy-MM-dd HH:mm:ss"));
//        /**
//         * 更新人
//         */
//        esEntity.setUpdateBy(makeBack.getUpdateBy());
//        /**
//         * 更新时间
//         */
//        esEntity.setUpdateTime(makeBack.getUpdateTime()==null? null: DateUtils.formatDate(makeBack.getUpdateTime(),"yyyy-MM-dd HH:mm:ss"));
//        /**
//         * 执行状态0未完成 1完成
//         */
//        esEntity.setBackStatus(makeBack.getBackStatus());
//
//        /**
//         * 任务标题
//         */
//        esEntity.setTitle(makeManage.getTitle());
//        /**
//         * 任务链接
//         */
////        esEntity.setTaskUrl(makeManage.getTaskUrl());
//        /**
//         * 期限开始时间
//         */
//        esEntity.setBeginTime(makeManage.getBeginTime()==null? null:DateUtils.formatDate(makeManage.getBeginTime(),"yyyy-MM-dd HH:mm:ss"));
//        /**
//         * 期限结束时间
//         */
//        esEntity.setEndTime(makeManage.getEndTime()==null? null:DateUtils.formatDate(makeManage.getEndTime(),"yyyy-MM-dd HH:mm:ss"));
//        /**
//         * 完成方式0手动 1自动
//         */
////        esEntity.setDoneMethod(makeManage.getDoneMethod());
//        /**
//         * 任务说明
//         */
//        esEntity.setRemark(makeManage.getRemark());
//        /**
//         * 发布状态0草稿 1已发布 2撤销
//         */
//        esEntity.setPublishStatus(makeManage.getPublishStatus());
//        /**
//         * 执行状态0执行中 1完成
//         */
//        esEntity.setExecuteStatus(makeManage.getExecuteStatus());
//        /**
//         * 删除标识0正常 1删除
//         */
//        esEntity.setDelFlag(makeManage.getDelFlag());
//        /**
//         * 执行反馈表名
//         */
//        esEntity.setExcuteBackTable(makeManage.getExcuteBackTable());
//        /**
//         * 分享渠道编号(英文逗号隔开字典make_chanel)
//         */
//        esEntity.setShareChannelCode(makeManage.getShareChannelCode());
//        /**
//         * 分享渠道名称(英文逗号隔开字典make_chanel)
//         */
//        esEntity.setShareChannelName(makeManage.getShareChannelName());
//        /**
//         * 任务要求编号(英文逗号隔开字典make_demand)
//         */
//        esEntity.setDemandCode(makeManage.getDemandCode());
//        /**
//         * 任务要求名称(英文逗号隔开字典make_demand)
//         */
//        esEntity.setDemandName(makeManage.getDemandName());
//        /**
//         * 执行反馈预期总数
//         */
//        esEntity.setExcuteBackCount(makeManage.getExcuteBackCount());
//
//        /**
//         * 角色code，逗号分隔
//         */
//        esEntity.setRoleCode(makeManage.getRoleCode());
        return esEntity;
    }

    @Override
    public User getUserInfoById(User user){
        Orgnization orgEntity = orgnizationDao.findOrgByUserId(user.getId());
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
    public void delBackEs(String makeId) throws Exception{
        //先删除执行范围
//        MakeManage makeManage = makeManageDao.selectById(makeId);
//        this.baseMapper.deleteDataByMakeId(makeId);
//
//        EsRequestModel model = new EsRequestModel();
//        model.setMakeId(makeId);
//        BoolQueryBuilder queryBuilder = this.esService.createQueryBuilder(model);
//        this.esService.deleteByQuery(queryBuilder);
    }

    @Transactional
    @Override
    public void updateBackEs(MakeBack makeBack) throws Exception{
//        User user = makeBack.getUser();
//        EsArticleData esArticleData = new EsArticleData();
//        esArticleData.setId(makeBack.getId());
//        esArticleData.setEsId(makeBack.getId());
//        esArticleData.setEsIndexName(EsSearchConfig.indexName);
//        esArticleData.setEsTypeName(EsSearchConfig.indexTypes[0]);
//        esArticleData.setBackStatus(makeBack.getBackStatus());
//        esArticleData.setUpdateBy(user.getId());
//        esArticleData.setUpdateTime(DateUtils.formatDate(new Date(),"yyyy-MM-dd HH:mm:ss"));
//        esArticleData.setCommentTxt(makeBack.getCommentTxt());
//        UpdateResponse updateResponse = esService.update(esArticleData);
//        updateResponse.status();
//
//        MakeBack entity=this.saveOrUpdateBack(makeBack,user);

    }
}
