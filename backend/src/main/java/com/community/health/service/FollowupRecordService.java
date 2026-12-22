package com.community.health.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.community.health.dto.RecordQuery;
import com.community.health.entity.FollowupRecord;

import java.util.List;

public interface FollowupRecordService extends IService<FollowupRecord> {

    IPage<FollowupRecord> pageQuery(RecordQuery query);

    String createRecord(FollowupRecord record);

    void updateRecord(FollowupRecord record);

    void deleteRecord(String id);

    List<FollowupRecord> listByPlan(String planId);
}
