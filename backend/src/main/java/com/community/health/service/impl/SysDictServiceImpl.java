package com.community.health.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.community.health.common.BusinessException;
import com.community.health.entity.SysDict;
import com.community.health.mapper.SysDictMapper;
import com.community.health.service.SysDictService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 数据字典服务
 */
@Service
public class SysDictServiceImpl extends ServiceImpl<SysDictMapper, SysDict> implements SysDictService {

    @Override
    public List<SysDict> listByType(String dictType) {
        return list(new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getDictType, dictType)
                .eq(SysDict::getStatus, 1)
                .orderByAsc(SysDict::getSort));
    }

    @Override
    public List<SysDict> listAll(String dictType) {
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dictType)) {
            wrapper.eq(SysDict::getDictType, dictType);
        }
        wrapper.orderByAsc(SysDict::getDictType).orderByAsc(SysDict::getSort);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveDict(SysDict dict) {
        dict.setId(null);
        if (!StringUtils.hasText(dict.getDictType()) || !StringUtils.hasText(dict.getDictCode())) {
            throw new BusinessException("字典类型与编码不能为空");
        }
        long exists = count(new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getDictType, dict.getDictType())
                .eq(SysDict::getDictCode, dict.getDictCode()));
        if (exists > 0) {
            throw new BusinessException("同一字典类型下编码不能重复");
        }
        if (dict.getStatus() == null) {
            dict.setStatus(1);
        }
        save(dict);
        return dict.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDict(SysDict dict) {
        if (dict.getId() == null || getById(dict.getId()) == null) {
            throw new BusinessException("字典项不存在");
        }
        updateById(dict);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDict(String id) {
        removeById(id);
    }
}
