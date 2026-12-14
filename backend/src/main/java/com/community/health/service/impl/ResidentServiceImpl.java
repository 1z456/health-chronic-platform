package com.community.health.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.community.health.entity.Resident;
import com.community.health.mapper.ResidentMapper;
import com.community.health.service.ResidentService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ResidentServiceImpl extends ServiceImpl<ResidentMapper, Resident> implements ResidentService {

    @Override
    public IPage<Resident> pageList(int pageNum, int pageSize, String keyword) {
        Page<Resident> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Resident> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Resident::getName, keyword)
                    .or().like(Resident::getIdCard, keyword)
                    .or().like(Resident::getPhone, keyword);
        }
        wrapper.orderByDesc(Resident::getCreateTime);
        return this.page(page, wrapper);
    }
}
