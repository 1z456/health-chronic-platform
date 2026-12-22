package com.community.health.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.community.health.dto.PlanQuery;
import com.community.health.entity.FollowupPlan;

import java.util.List;
import java.util.Map;

public interface FollowupPlanService extends IService<FollowupPlan> {

    IPage<FollowupPlan> pageQuery(PlanQuery query);

    String createPlan(FollowupPlan plan);

    void updatePlan(FollowupPlan plan);

    FollowupPlan detail(String id);

    void deletePlan(String id);

    void abortPlan(String id);

    /** 查询未来 days 天内到期及已逾期的计划 */
    List<FollowupPlan> dueList(int days);

    Map<String, Long> statusSummary();
}
