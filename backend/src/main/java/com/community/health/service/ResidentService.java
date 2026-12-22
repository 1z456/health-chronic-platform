package com.community.health.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.community.health.dto.ResidentQuery;
import com.community.health.entity.Resident;
import com.community.health.vo.ResidentDetailVO;

import java.util.List;
import java.util.Map;

public interface ResidentService extends IService<Resident> {

    IPage<Resident> pageQuery(ResidentQuery query);

    ResidentDetailVO detail(String id);

    String createResident(Resident resident);

    void updateResident(Resident resident);

    void deleteResident(String id);

    List<Map<String, Object>> options(String keyword);

    Resident getByArchiveNo(String archiveNo);
}
