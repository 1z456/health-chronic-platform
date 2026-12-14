package com.community.health.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.community.health.common.Result;
import com.community.health.entity.ChronicDisease;
import com.community.health.entity.FollowupPlan;
import com.community.health.entity.Resident;
import com.community.health.mapper.ChronicDiseaseMapper;
import com.community.health.mapper.FollowupPlanMapper;
import com.community.health.mapper.ResidentMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 数据看板统计
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final ResidentMapper residentMapper;
    private final ChronicDiseaseMapper chronicMapper;
    private final FollowupPlanMapper followupMapper;

    public DashboardController(ResidentMapper residentMapper,
                               ChronicDiseaseMapper chronicMapper,
                               FollowupPlanMapper followupMapper) {
        this.residentMapper = residentMapper;
        this.chronicMapper = chronicMapper;
        this.followupMapper = followupMapper;
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> map = new HashMap<>();
        map.put("residentTotal", residentMapper.selectCount(new QueryWrapper<>()));
        map.put("hypertension", chronicMapper.selectCount(
                new QueryWrapper<ChronicDisease>().eq("disease_type", "HYPERTENSION")));
        map.put("diabetes", chronicMapper.selectCount(
                new QueryWrapper<ChronicDisease>().eq("disease_type", "DIABETES")));
        map.put("pendingFollowup", followupMapper.selectCount(
                new QueryWrapper<FollowupPlan>().eq("status", "PENDING")));
        return Result.success(map);
    }
}
