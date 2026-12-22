package com.community.health.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.community.health.common.BusinessException;
import com.community.health.common.UserContext;
import com.community.health.dto.PlanQuery;
import com.community.health.entity.ChronicDisease;
import com.community.health.entity.FollowupPlan;
import com.community.health.entity.FollowupRecord;
import com.community.health.entity.Resident;
import com.community.health.mapper.ChronicDiseaseMapper;
import com.community.health.mapper.FollowupPlanMapper;
import com.community.health.mapper.FollowupRecordMapper;
import com.community.health.mapper.ResidentMapper;
import com.community.health.service.FollowupPlanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 随访计划服务
 */
@Service
public class FollowupPlanServiceImpl extends ServiceImpl<FollowupPlanMapper, FollowupPlan> implements FollowupPlanService {

    private final ChronicDiseaseMapper chronicMapper;
    private final ResidentMapper residentMapper;
    private final FollowupRecordMapper recordMapper;

    public FollowupPlanServiceImpl(ChronicDiseaseMapper chronicMapper, ResidentMapper residentMapper,
                                   FollowupRecordMapper recordMapper) {
        this.chronicMapper = chronicMapper;
        this.residentMapper = residentMapper;
        this.recordMapper = recordMapper;
    }

    @Override
    public IPage<FollowupPlan> pageQuery(PlanQuery query) {
        LambdaQueryWrapper<FollowupPlan> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(FollowupPlan::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getDoctorName())) {
            wrapper.like(FollowupPlan::getDoctorName, query.getDoctorName());
        }
        if (StringUtils.hasText(query.getResidentId())) {
            wrapper.eq(FollowupPlan::getResidentId, query.getResidentId());
        }
        if (StringUtils.hasText(query.getDiseaseType())) {
            List<String> chronicIds = chronicMapper.selectList(new LambdaQueryWrapper<ChronicDisease>()
                            .select(ChronicDisease::getId)
                            .eq(ChronicDisease::getDiseaseType, query.getDiseaseType()))
                    .stream().map(ChronicDisease::getId).toList();
            if (chronicIds.isEmpty()) {
                return new Page<>(query.getCurrent(), query.getSize(), 0);
            }
            wrapper.in(FollowupPlan::getChronicId, chronicIds);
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
            wrapper.in(FollowupPlan::getResidentId, ids);
        }
        if (Boolean.TRUE.equals(query.getDue())) {
            wrapper.in(FollowupPlan::getStatus, "待执行", "进行中")
                    .le(FollowupPlan::getNextDate, LocalDate.now().plusDays(7));
        }
        // 待执行/进行中的计划优先展示，其次按下次随访日期升序，最后按创建时间倒序
        wrapper.last("ORDER BY FIELD(status,'待执行','进行中','已完成','已中止'), next_date ASC, create_time DESC");
        Page<FollowupPlan> page = page(new Page<>(query.getCurrent(), query.getSize()), wrapper);
        fillInfo(page.getRecords());
        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createPlan(FollowupPlan plan) {
        plan.setId(null);
        ChronicDisease chronic = chronicMapper.selectById(plan.getChronicId());
        if (chronic == null) {
            throw new BusinessException("慢病档案不存在");
        }
        plan.setResidentId(chronic.getResidentId());
        if (plan.getStartDate() == null) {
            plan.setStartDate(LocalDate.now());
        }
        if (plan.getCycleDays() == null || plan.getCycleDays() <= 0) {
            plan.setCycleDays(90);
        }
        if (!StringUtils.hasText(plan.getCycleType())) {
            plan.setCycleType("每季度一次");
        }
        if (plan.getEndDate() == null) {
            plan.setEndDate(plan.getStartDate().plusYears(1));
        }
        if (!plan.getEndDate().isAfter(plan.getStartDate())) {
            throw new BusinessException("计划结束日期必须晚于开始日期");
        }
        if (plan.getNextDate() == null) {
            plan.setNextDate(plan.getStartDate());
        }
        if (plan.getNextDate().isBefore(plan.getStartDate()) || plan.getNextDate().isAfter(plan.getEndDate())) {
            throw new BusinessException("下次随访日期需在计划开始与结束日期之间");
        }
        if (!StringUtils.hasText(plan.getDoctorName())) {
            plan.setDoctorName(UserContext.getRealName());
        }
        plan.setStatus("待执行");
        save(plan);
        return plan.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePlan(FollowupPlan plan) {
        FollowupPlan origin = getById(plan.getId());
        if (origin == null) {
            throw new BusinessException("随访计划不存在");
        }
        if ("已中止".equals(origin.getStatus())) {
            throw new BusinessException("已中止的计划不可修改，请新建计划");
        }
        if (StringUtils.hasText(plan.getChronicId()) && !plan.getChronicId().equals(origin.getChronicId())) {
            throw new BusinessException("不支持修改计划关联的慢病档案，请新建计划");
        }
        if (StringUtils.hasText(plan.getStatus())
                && !java.util.List.of("待执行", "进行中", "已完成", "已中止").contains(plan.getStatus())) {
            throw new BusinessException("计划状态不合法");
        }
        if ("已完成".equals(origin.getStatus()) && "待执行".equals(plan.getStatus())) {
            throw new BusinessException("已完成的计划不能重新置为待执行");
        }
        // 关联字段不允许通过编辑修改，避免计划与居民/慢病档案错位
        plan.setChronicId(null);
        plan.setResidentId(null);
        LocalDate start = plan.getStartDate() == null ? origin.getStartDate() : plan.getStartDate();
        LocalDate end = plan.getEndDate() == null ? origin.getEndDate() : plan.getEndDate();
        if (start != null && end != null && !end.isAfter(start)) {
            throw new BusinessException("计划结束日期必须晚于开始日期");
        }
        LocalDate next = plan.getNextDate() == null ? origin.getNextDate() : plan.getNextDate();
        if (next != null && start != null && next.isBefore(start)) {
            throw new BusinessException("下次随访日期不能早于计划开始日期");
        }
        updateById(plan);
    }

    @Override
    public FollowupPlan detail(String id) {
        FollowupPlan plan = getById(id);
        if (plan == null) {
            throw new BusinessException("随访计划不存在");
        }
        fillInfo(List.of(plan));
        return plan;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePlan(String id) {
        if (getById(id) == null) {
            throw new BusinessException("随访计划不存在");
        }
        long records = recordMapper.selectCount(new LambdaQueryWrapper<FollowupRecord>()
                .eq(FollowupRecord::getPlanId, id));
        if (records > 0) {
            throw new BusinessException("该计划已产生 " + records + " 条随访记录，无法删除；如不再随访请改为中止");
        }
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void abortPlan(String id) {
        FollowupPlan plan = getById(id);
        if (plan == null) {
            throw new BusinessException("随访计划不存在");
        }
        if ("已完成".equals(plan.getStatus())) {
            throw new BusinessException("已完成的计划无法中止");
        }
        if ("已中止".equals(plan.getStatus())) {
            throw new BusinessException("该计划已是中止状态");
        }
        plan.setStatus("已中止");
        updateById(plan);
    }

    @Override
    public List<FollowupPlan> dueList(int days) {
        List<FollowupPlan> list = list(new LambdaQueryWrapper<FollowupPlan>()
                .in(FollowupPlan::getStatus, "待执行", "进行中")
                .le(FollowupPlan::getNextDate, LocalDate.now().plusDays(days))
                .orderByAsc(FollowupPlan::getNextDate));
        fillInfo(list);
        return list;
    }

    @Override
    public Map<String, Long> statusSummary() {
        Map<String, Long> result = new LinkedHashMap<>();
        for (String status : new String[]{"待执行", "进行中", "已完成", "已中止"}) {
            result.put(status, count(new LambdaQueryWrapper<FollowupPlan>().eq(FollowupPlan::getStatus, status)));
        }
        return result;
    }

    private void fillInfo(List<FollowupPlan> records) {
        if (records.isEmpty()) {
            return;
        }
        List<String> residentIds = records.stream().map(FollowupPlan::getResidentId).distinct().toList();
        Map<String, Resident> residents = residentMapper.selectBatchIds(residentIds).stream()
                .collect(Collectors.toMap(Resident::getId, Function.identity()));
        List<String> chronicIds = records.stream().map(FollowupPlan::getChronicId).distinct().toList();
        Map<String, ChronicDisease> chronics = chronicMapper.selectBatchIds(chronicIds).stream()
                .collect(Collectors.toMap(ChronicDisease::getId, Function.identity()));
        for (FollowupPlan plan : records) {
            Resident resident = residents.get(plan.getResidentId());
            if (resident != null) {
                plan.setResidentName(resident.getName());
                plan.setArchiveNo(resident.getArchiveNo());
                plan.setPhone(resident.getPhone());
            }
            ChronicDisease chronic = chronics.get(plan.getChronicId());
            if (chronic != null) {
                plan.setDiseaseType(chronic.getDiseaseType());
            }
        }
    }
}
