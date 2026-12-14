package com.community.health.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.community.health.entity.ChronicDisease;
import com.community.health.mapper.ChronicDiseaseMapper;
import com.community.health.service.ChronicDiseaseService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ChronicDiseaseServiceImpl extends ServiceImpl<ChronicDiseaseMapper, ChronicDisease> implements ChronicDiseaseService {

    @Override
    public IPage<ChronicDisease> pageList(int pageNum, int pageSize, String diseaseType, Long residentId) {
        Page<ChronicDisease> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ChronicDisease> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(diseaseType)) {
            wrapper.eq(ChronicDisease::getDiseaseType, diseaseType);
        }
        if (residentId != null) {
            wrapper.eq(ChronicDisease::getResidentId, residentId);
        }
        wrapper.orderByDesc(ChronicDisease::getCreateTime);
        return this.page(page, wrapper);
    }
}
