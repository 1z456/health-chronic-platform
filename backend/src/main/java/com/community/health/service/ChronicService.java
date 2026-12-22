package com.community.health.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.community.health.dto.ChronicQuery;
import com.community.health.entity.ChronicDisease;

import java.util.List;

public interface ChronicService extends IService<ChronicDisease> {

    IPage<ChronicDisease> pageQuery(ChronicQuery query);

    String createChronic(ChronicDisease chronic);

    void updateChronic(ChronicDisease chronic);

    void deleteChronic(String id);

    List<ChronicDisease> listByResident(String residentId);
}
