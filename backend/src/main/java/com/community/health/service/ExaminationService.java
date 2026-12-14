package com.community.health.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.community.health.entity.Examination;

public interface ExaminationService extends IService<Examination> {

    IPage<Examination> pageList(int pageNum, int pageSize, Long residentId);
}
