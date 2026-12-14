package com.community.health.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.community.health.entity.Resident;

public interface ResidentService extends IService<Resident> {

    IPage<Resident> pageList(int pageNum, int pageSize, String keyword);
}
