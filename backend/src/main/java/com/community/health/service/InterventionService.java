package com.community.health.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.community.health.entity.InterventionRecord;

import java.util.List;

public interface InterventionService extends IService<InterventionRecord> {

    List<InterventionRecord> listByResident(String residentId);

    List<InterventionRecord> listByFollowup(String followupId);

    String createIntervention(InterventionRecord record);

    void deleteIntervention(String id);
}
