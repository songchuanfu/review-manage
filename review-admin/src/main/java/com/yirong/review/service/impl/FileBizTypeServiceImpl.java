package com.yirong.review.service.impl;


import cn.hutool.core.lang.UUID;
import com.yirong.csp.common.entity.User;
import com.yirong.csp.common.service.impl.BaseServiceImpl;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.FileBizType;
import com.yirong.review.entity.FileConfig;
import com.yirong.review.constant.AbstractOpenProvince;
import com.yirong.review.constant.EditorFileEnum;
import com.yirong.review.constant.GlobalConstant;
import com.yirong.review.dao.FileBizTypeDao;
import com.yirong.review.dao.FileConfigDao;
import com.yirong.review.service.IFileBizTypeService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author grenyao
 * @Company 福建亿榕信息技术有限公司
 * @since 2020/9/1
 */

@Service
@Slf4j
public class FileBizTypeServiceImpl extends BaseServiceImpl<FileBizTypeDao, FileBizType> implements IFileBizTypeService {


    @Autowired
    private FileConfigDao fileConfigDao;



    @Autowired
    private AbstractOpenProvince abstractOpenProvince;


    @Override
    @Transactional
    public Result<FileBizType> saveOrUpdateFileBiz(User user, FileBizType fileBizType){
        Map<String,Object> map = abstractOpenProvince.getParamMap(user);
        if(map.get("province") != null){
            fileBizType.setProvince((String) map.get("province"));
        }
        fileBizType.setProvince((String) map.get("province"));
        //如果ID是为空则是新增，
        if(StringUtils.isBlank(fileBizType.getId())){
            map.put("fileValue",fileBizType.getFileValue());
            //判断业务值的唯一性
            List<FileBizType> dbFileBizType = this.baseMapper.findList(map);
            if(dbFileBizType != null && dbFileBizType.size() > 0){
                return Result.failed("存在该业务的值，请重新设置");
            }
            //该业务的键设置成固定的
            fileBizType.setFileKey(GlobalConstant.FILE_BIZ_NAME);
            //如果是百度编辑器则设置成内置的
            if(fileBizType.getFileName().contains(GlobalConstant.BIADU_BIZ_NAME)){
                fileBizType.setIsSys("0");
                fileBizType.setId(GlobalConstant.BAIDU_EDITOR_BID);
                fileBizType.setFileValue(GlobalConstant.BIADU_BIZ_NAME);
            }else{
                fileBizType.setIsSys("1");
            }
            this.baseMapper.insert(fileBizType);
            //根据类型获取文件配置信息
            List<FileConfig> list = initFileConfig(fileBizType.getId());
            fileConfigDao.insertBatch(list);
            return Result.succeed(fileBizType,"操作成功");
        }else{
            //修改分为两种，一种是改类型为是否是百度编辑器的，一种是没有改类型
            FileBizType oldFileBizType = this.getById(fileBizType.getId());
            //获取新的和旧的类型字段对比，如果相等则不更新fileConfig，如果不等则更新fileConfig
            this.baseMapper.updateById(fileBizType);
//            String oldIsBaidu = oldFileBizType.getIsBaidu();
//            String newIsBaidu = fileBizType.getIsBaidu();
//            if (!oldIsBaidu.equals(newIsBaidu)){
//                log.info("类型不相等，修改fileConfig配置");
//                //先删除原本的配置类型，删除成功返回值是大于1 然后初始化配置,
//                int delCode = fileConfigDao.deleteBatchBizId(fileBizType.getId());
//                if(delCode >= 1){
//                    log.info("删除成功，重新初始化配置数据");
//                    List<FileConfig> list = initFileConfig(fileBizType.getId());
//                    fileConfigDao.insertBatch(list);
//                }
//            }
        }
        return Result.succeed("操作成功");
    }

    @Override
    @Transactional
    public Result<?> deleteById(User user, String id) {
        FileBizType fileBizType = this.baseMapper.selectById(id);
        if("0".equals(fileBizType.getIsSys())){
            return Result.failed("百度编辑器不允许删除");
        }
        int rowIndex = this.baseMapper.deleteById(id);
        if(rowIndex < 1){
            return Result.succeed("删除失败");
        }
        fileConfigDao.deleteBatchBizId(id);
        return Result.succeed("删除成功");
    }

    @Override
    public List<FileBizType> list(Map<String,Object> map) {
        return this.baseMapper.findList(map);
    }

    @Override
    @Transactional
    public Result<?> addFileBizInit(User user) {
        //在数据库里获取没有省网的数据。
        List<FileBizType> list = this.baseMapper.findByEmptyProvince();
        Map<String,Object> map = abstractOpenProvince.getParamMap(user);
        String province = (String) map.get("province");
        list.forEach(item->{
            List<FileConfig> fileConfigList = fileConfigDao.findByBizId(item.getId());
            String id = UUID.randomUUID().toString();
            id = id.replace("-", "");
            item.setProvince(province);
            item.setId(id);
            for (FileConfig fileConfig : fileConfigList){
                log.info("初始化插入信息");
                String configId = UUID.randomUUID().toString();
                configId = configId.replace("-", "");
                fileConfig.setId(configId);
                fileConfig.setBizId(id);
                fileConfigDao.insert(fileConfig);
            }
            this.baseMapper.insert(item);
        });
        return Result.succeed("初始化成功");
    }

    @Override
    public List<FileBizType> getList(User user) {
        Map<String,Object> map = abstractOpenProvince.getParamMap(user);
        return this.baseMapper.findList(map);
    }


    /**
     * 初始化文件配置
     * @param bizId  文件类型ID
     */
    public List<FileConfig> initFileConfig(String bizId){
        List<FileConfig> list = new ArrayList<>();

        for(EditorFileEnum editorFileEnum : EditorFileEnum.values()){
            if(!editorFileEnum.isCommon()){
                continue;
            }
            FileConfig fileConfig = new FileConfig();
            fileConfig.setBizId(bizId);
            fileConfig.setFileType(editorFileEnum.getFileType());
            fileConfig.setAllowFiles(editorFileEnum.getAllowFiles());
            fileConfig.setMaxSize(editorFileEnum.getMaxSize());
            list.add(fileConfig);
        }

        return list;
    }




}
