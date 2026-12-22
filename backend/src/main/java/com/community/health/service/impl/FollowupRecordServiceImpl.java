package com.community.health.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.community.health.common.BusinessException;
import com.community.health.common.UserContext;
import com.community.health.dto.RecordQuery;
import com.community.health.entity.ChronicDisease;
import com.community.health.entity.FollowupPlan;
import com.community.health.entity.FollowupRecord;
import com.community.health.entity.Resident;
import com.community.health.mapper.ChronicDiseaseMapper;
import com.community.health.mapper.FollowupPlanMapper;
import com.community.health.mapper.FollowupRecordMapper;
import com.community.health.mapper.ResidentMapper;
import com.community.health.service.AlertService;
import com.community.health.service.FollowupRecordService;
import com.community.health.util.IndicatorEvaluator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 随访记录与干预服务
 */
@Service
public class FollowupRecordServiceImpl extends ServiceImpl<FollowupRecordMapper, FollowupRecord>
        implements FollowupRecordService {

    private final FollowupPlanMapper planMapper;
    private final ChronicDiseaseMapper chronicMapper;
    private final ResidentMapper residentMapper;
    private final AlertService alertService;
    private final IndicatorEvaluator evaluator;

    public FollowupRecordServiceImpl(FollowupPlanMapper planMapper, ChronicDiseaseMapper chronicMapper,
                                     ResidentMapper residentMapper, AlertService alertService,
                                     IndicatorEvaluator evaluator) {
        this.planMapper = planMapper;
        this.chronicMapper = chronicMapper;
        this.residentMapper = residentMapper;
        this.alertService = alertService;
        this.evaluator = evaluator;
    }

    @Override
    public IPage<FollowupRecord> pageQuery(RecordQuery query) {
        LambdaQueryWrapper<FollowupRecord> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getPlanId())) {
            wrapper.eq(FollowupRecord::getPlanId, query.getPlanId());
        }
        if (StringUtils.hasText(query.getResidentId())) {
            wrapper.eq(FollowupRecord::getResidentId, query.getResidentId());
        }
        if (query.getStartDate() != null) {
            wrapper.ge(FollowupRecord::getFollowupDate, query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le(FollowupRecord::getFollowupDate, query.getEndDate());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            String kw = query.getKeyword().trim();
            List<String> ids = residentMapper.selectList(new LambdaQueryWrapper<Resident>()
                            .select(Resident::getId)
                            .and(w -> w.like(Resident::getName, kw).or().like(Resident::getArchiveNo, kw)))
                    .stream().map(Resident::getId).toList();
            if (ids.isEmpty()) {
                return new Page<>(query.getCurrent(), query.getSize(), 0);
            }
            wrapper.in(FollowupRecord::getResidentId, ids);
        }
        wrapper.orderByDesc(FollowupRecord::getFollowupDate).orderByDesc(FollowupRecord::getCreateTime);
        Page<FollowupRecord> page = page(new Page<>(query.getCurrent(), query.getSize()), wrapper);
        fillInfo(page.getRecords());
        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createRecord(FollowupRecord record) {
        record.setId(null);
        FollowupPlan plan = planMapper.selectById(record.getPlanId());
        if (plan == null) {
            throw new BusinessException("随访计划不存在");
        }
        if ("已中止".equals(plan.getStatus())) {
            throw new BusinessException("该随访计划已中止，无法登记随访记录");
        }
        if ("已完成".equals(plan.getStatus())) {
            throw new BusinessException("该随访计划已完成，如需继续随访请新建计划");
        }
        record.setResidentId(plan.getResidentId());
        record.setChronicId(plan.getChronicId());
        if (!StringUtils.hasText(record.getFollowupType())) {
            record.setFollowupType(plan.getFollowupType());
        }
        if (!StringUtils.hasText(record.getDoctorName())) {
            record.setDoctorName(UserContext.getRealName());
        }
        if (record.getFollowupDate() == null) {
            record.setFollowupDate(LocalDate.now());
        }
        validateDates(plan, record.getFollowupDate(), record.getNextDate());
        int cycle = plan.getCycleDays() == null || plan.getCycleDays() <= 0 ? 90 : plan.getCycleDays();
        if (record.getNextDate() == null) {
            record.setNextDate(record.getFollowupDate().plusDays(cycle));
        }
        save(record);

        alertService.createAlerts(record.getResidentId(), "随访", record.getId(),
                evaluator.evaluate(record.getSbp(), record.getDbp(), record.getFbg(), record.getHba1c(),
                        null, null, null, null));

        recalculatePlan(plan.getId());
        return record.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRecord(FollowupRecord record) {
        FollowupRecord origin = getById(record.getId());
        if (origin == null) {
            throw new BusinessException("随访记录不存在");
        }
        if (StringUtils.hasText(record.getPlanId()) && !record.getPlanId().equals(origin.getPlanId())) {
            throw new BusinessException("不支持修改随访记录所属的随访计划");
        }
        // 居民、慢病档案与计划绑定，禁止通过修改记录跨居民迁移数据
        record.setPlanId(origin.getPlanId());
        record.setResidentId(origin.getResidentId());
        record.setChronicId(origin.getChronicId());
        FollowupPlan plan = planMapper.selectById(origin.getPlanId());
        if (plan != null) {
            LocalDate date = record.getFollowupDate() == null ? origin.getFollowupDate() : record.getFollowupDate();
            LocalDate next = record.getNextDate() == null ? origin.getNextDate() : record.getNextDate();
            validateDates(plan, date, next);
        }
        updateById(record);
        alertService.removeBySource("随访", record.getId());
        alertService.createAlerts(origin.getResidentId(), "随访", record.getId(),
                evaluator.evaluate(record.getSbp(), record.getDbp(), record.getFbg(), record.getHba1c(),
                        null, null, null, null));
        // 随访日期或下次日期变化后，计划的下次随访日期与状态需要重新推算
        recalculatePlan(origin.getPlanId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecord(String id) {
        FollowupRecord origin = getById(id);
        if (origin == null) {
            throw new BusinessException("随访记录不存在");
        }
        removeById(id);
        alertService.removeBySource("随访", id);
        // 删除记录后回退计划的下次随访日期，避免计划停留在已删除记录推算出的日期上
        recalculatePlan(origin.getPlanId());
    }

    @Override
    public List<FollowupRecord> listByPlan(String planId) {
        List<FollowupRecord> list = list(new LambdaQueryWrapper<FollowupRecord>()
                .eq(FollowupRecord::getPlanId, planId)
                .orderByDesc(FollowupRecord::getFollowupDate));
        fillInfo(list);
        return list;
    }

    /**
     * 随访日期校验：不能晚于今天、不能早于计划开始日期，下次随访日期必须晚于本次
     */
    private void validateDates(FollowupPlan plan, LocalDate followupDate, LocalDate nextDate) {
        if (followupDate == null) {
            throw new BusinessException("随访日期不能为空");
        }
        if (followupDate.isAfter(LocalDate.now())) {
            throw new BusinessException("随访日期不能晚于今天");
        }
        if (plan.getStartDate() != null && followupDate.isBefore(plan.getStartDate())) {
            throw new BusinessException("随访日期不能早于计划开始日期（" + plan.getStartDate() + "）");
        }
        if (nextDate != null && !nextDate.isAfter(followupDate)) {
            throw new BusinessException("下次随访日期必须晚于本次随访日期");
        }
    }

    /**
     * 以计划下最新的一条随访记录为准，重新推算下次随访日期与计划状态；
     * 记录增、改、删都复用该方法，保证计划与记录始终一致。
     */
    private void recalculatePlan(String planId) {
        if (!StringUtils.hasText(planId)) {
            return;
        }
        FollowupPlan plan = planMapper.selectById(planId);
        if (plan == null || "已中止".equals(plan.getStatus())) {
            return;
        }
        FollowupRecord latest = getOne(new LambdaQueryWrapper<FollowupRecord>()
                .eq(FollowupRecord::getPlanId, planId)
                .orderByDesc(FollowupRecord::getFollowupDate)
                .orderByDesc(FollowupRecord::getCreateTime)
                .last("limit 1"), false);
        if (latest == null) {
            plan.setNextDate(plan.getStartDate());
            plan.setStatus("待执行");
        } else {
            LocalDate next = latest.getNextDate();
            if (next == null) {
                int cycle = plan.getCycleDays() == null || plan.getCycleDays() <= 0 ? 90 : plan.getCycleDays();
                next = latest.getFollowupDate().plusDays(cycle);
            }
            plan.setNextDate(next);
            plan.setStatus(plan.getEndDate() != null && next.isAfter(plan.getEndDate()) ? "已完成" : "进行中");
        }
        planMapper.updateById(plan);
    }

    private void fillInfo(List<FollowupRecord> records) {
        if (records.isEmpty()) {
            return;
        }
        List<String> residentIds = records.stream().map(FollowupRecord::getResidentId)
                .filter(java.util.Objects::nonNull).distinct().toList();
        Map<String, Resident> residents = residentIds.isEmpty() ? Map.of()
                : residentMapper.selectBatchIds(residentIds).stream()
                .collect(Collectors.toMap(Resident::getId, Function.identity()));
        List<String> chronicIds = records.stream().map(FollowupRecord::getChronicId)
                .filter(java.util.Objects::nonNull).distinct().toList();
        Map<String, ChronicDisease> chronics = chronicIds.isEmpty() ? Map.of()
                : chronicMapper.selectBatchIds(chronicIds).stream()
                .collect(Collectors.toMap(ChronicDisease::getId, Function.identity()));
        for (FollowupRecord record : records) {
            Resident resident = residents.get(record.getResidentId());
            if (resident != null) {
                record.setResidentName(resident.getName());
                record.setArchiveNo(resident.getArchiveNo());
            }
            ChronicDisease chronic = chronics.get(record.getChronicId());
            if (chronic != null) {
                record.setDiseaseType(chronic.getDiseaseType());
            }
        }
    }
}
