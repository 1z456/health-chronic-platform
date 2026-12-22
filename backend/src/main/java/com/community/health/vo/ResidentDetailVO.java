package com.community.health.vo;

import com.community.health.entity.ChronicDisease;
import com.community.health.entity.FollowupPlan;
import com.community.health.entity.FollowupRecord;
import com.community.health.entity.HealthAlert;
import com.community.health.entity.InterventionRecord;
import com.community.health.entity.PhysicalExam;
import com.community.health.entity.Resident;
import lombok.Data;

import java.util.List;

@Data
public class ResidentDetailVO {
    private Resident resident;
    private List<PhysicalExam> exams;
    private List<ChronicDisease> chronics;
    private List<FollowupPlan> plans;
    private List<FollowupRecord> records;
    private List<InterventionRecord> interventions;
    private List<HealthAlert> alerts;
    private List<TrendPointVO> trend;
}
