package com.yirong.review.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yirong.csp.common.service.impl.BaseServiceImpl;
import com.yirong.csp.common.vo.PageResult;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.FileConfig;
import com.yirong.review.dao.FileConfigDao;
import com.yirong.review.service.IFileConfigService;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author grenyao
 * @Company 福建亿榕信息技术有限公司
 * @since 2020/9/1
 */

@Service
public class FileConfigServiceImpl extends BaseServiceImpl<FileConfigDao, FileConfig> implements IFileConfigService {

    @Override
    public PageResult<FileConfig> findList(Map<String, Object> params) {
        Page<FileConfig> page = new Page<FileConfig>((long) MapUtils.getInteger(params, "page").intValue(), (long) MapUtils.getInteger(params, "limit").intValue());
        List<FileConfig> list = baseMapper.findList(page, params);
        PageResult.PageResultBuilder<FileConfig> builder = PageResult.builder();
        return builder.data(list).code(0).count(Long.valueOf(page.getTotal())).build();
    }

    @Override
    public Result<?> update(FileConfig fileConfig) {
        this.baseMapper.updateById(fileConfig);
        return Result.succeed("操作成功");
    }

    @Override
    public List<FileConfig> findByBizId(String bizId) {
        return this.baseMapper.findByBizId(bizId);
    }

    @Override
    public FileConfig selectFileConfig(Map<String, Object> params) {
        Page<FileConfig> page = new Page<FileConfig>(1, 1);
        List<FileConfig> list = baseMapper.findList(page, params);
        if (list != null && list.size() > 0) {
            return list.get(0);
        } else {
            return null;
        }
    }


}
