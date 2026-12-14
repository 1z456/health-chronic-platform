package com.community.health.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.community.health.entity.ChronicDisease;

public interface ChronicDiseaseService extends IService<ChronicDisease> {

    IPage<ChronicDisease> pageList(int pageNum, int pageSize, String diseaseType, Long residentId);
}
