package com.community.health.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.community.health.entity.Examination;
import com.community.health.mapper.ExaminationMapper;
import com.community.health.service.ExaminationService;
import org.springframework.stereotype.Service;

@Service
public class ExaminationServiceImpl extends ServiceImpl<ExaminationMapper, Examination> implements ExaminationService {

    @Override
    public IPage<Examination> pageList(int pageNum, int pageSize, Long residentId) {
        Page<Examination> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Examination> wrapper = new LambdaQueryWrapper<>();
        if (residentId != null) {
            wrapper.eq(Examination::getResidentId, residentId);
        }
        wrapper.orderByDesc(Examination::getExamDate);
        return this.page(page, wrapper);
    }
}
