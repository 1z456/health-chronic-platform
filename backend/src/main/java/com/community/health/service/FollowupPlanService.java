package com.community.health.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.community.health.entity.FollowupPlan;

public interface FollowupPlanService extends IService<FollowupPlan> {

    IPage<FollowupPlan> pageList(int pageNum, int pageSize, String status, Long residentId);
}
