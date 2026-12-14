package com.community.health.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.community.health.entity.FollowupPlan;
import com.community.health.mapper.FollowupPlanMapper;
import com.community.health.service.FollowupPlanService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class FollowupPlanServiceImpl extends ServiceImpl<FollowupPlanMapper, FollowupPlan> implements FollowupPlanService {

    @Override
    public IPage<FollowupPlan> pageList(int pageNum, int pageSize, String status, Long residentId) {
        Page<FollowupPlan> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<FollowupPlan> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(FollowupPlan::getStatus, status);
        }
        if (residentId != null) {
            wrapper.eq(FollowupPlan::getResidentId, residentId);
        }
        wrapper.orderByAsc(FollowupPlan::getPlanDate);
        return this.page(page, wrapper);
    }
}
