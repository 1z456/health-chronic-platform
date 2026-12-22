package com.community.health.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.community.health.common.BusinessException;
import com.community.health.dto.ChronicQuery;
import com.community.health.entity.ChronicDisease;
import com.community.health.entity.FollowupPlan;
import com.community.health.entity.Resident;
import com.community.health.mapper.ChronicDiseaseMapper;
import com.community.health.mapper.FollowupPlanMapper;
import com.community.health.mapper.ResidentMapper;
import com.community.health.service.ChronicService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 慢病档案服务
 */
@Service
public class ChronicServiceImpl extends ServiceImpl<ChronicDiseaseMapper, ChronicDisease> implements ChronicService {

    private final ResidentMapper residentMapper;
    private final FollowupPlanMapper planMapper;

    public ChronicServiceImpl(ResidentMapper residentMapper, FollowupPlanMapper planMapper) {
        this.residentMapper = residentMapper;
        this.planMapper = planMapper;
    }

    @Override
    public IPage<ChronicDisease> pageQuery(ChronicQuery query) {
        LambdaQueryWrapper<ChronicDisease> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getDiseaseType())) {
            wrapper.eq(ChronicDisease::getDiseaseType, query.getDiseaseType());
        }
        if (StringUtils.hasText(query.getGrade())) {
            wrapper.eq(ChronicDisease::getGrade, query.getGrade());
        }
        if (StringUtils.hasText(query.getManageStatus())) {
            wrapper.eq(ChronicDisease::getManageStatus, query.getManageStatus());
        }
        if (StringUtils.hasText(query.getResidentId())) {
            wrapper.eq(ChronicDisease::getResidentId, query.getResidentId());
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
            wrapper.in(ChronicDisease::getResidentId, ids);
        }
        wrapper.orderByDesc(ChronicDisease::getDiagnoseDate);
        Page<ChronicDisease> page = page(new Page<>(query.getCurrent(), query.getSize()), wrapper);
        fillResident(page.getRecords());
        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createChronic(ChronicDisease chronic) {
        chronic.setId(null);
        Resident resident = residentMapper.selectById(chronic.getResidentId());
        if (resident == null) {
            throw new BusinessException("居民档案不存在");
        }
        long exists = count(new LambdaQueryWrapper<ChronicDisease>()
                .eq(ChronicDisease::getResidentId, chronic.getResidentId())
                .eq(ChronicDisease::getDiseaseType, chronic.getDiseaseType()));
        if (exists > 0) {
            throw new BusinessException("该居民已存在" + chronic.getDiseaseType() + "慢病档案，请勿重复建档");
        }
        if (!StringUtils.hasText(chronic.getManageStatus())) {
            chronic.setManageStatus("管理中");
        }
        save(chronic);
        return chronic.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateChronic(ChronicDisease chronic) {
        ChronicDisease origin = chronic.getId() == null ? null : getById(chronic.getId());
        if (origin == null) {
            throw new BusinessException("慢病档案不存在");
        }
        // 居民与慢病档案一一对应，禁止通过编辑把档案迁移到其他居民
        if (StringUtils.hasText(chronic.getResidentId()) && !chronic.getResidentId().equals(origin.getResidentId())) {
            throw new BusinessException("不支持修改档案所属居民，请重新建档");
        }
        if (StringUtils.hasText(chronic.getDiseaseType()) && !chronic.getDiseaseType().equals(origin.getDiseaseType())) {
            long exists = count(new LambdaQueryWrapper<ChronicDisease>()
                    .eq(ChronicDisease::getResidentId, origin.getResidentId())
                    .eq(ChronicDisease::getDiseaseType, chronic.getDiseaseType()));
            if (exists > 0) {
                throw new BusinessException("该居民已存在" + chronic.getDiseaseType() + "慢病档案");
            }
        }
        chronic.setResidentId(null);
        updateById(chronic);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteChronic(String id) {
        long plans = planMapper.selectCount(new LambdaQueryWrapper<FollowupPlan>()
                .eq(FollowupPlan::getChronicId, id));
        if (plans > 0) {
            throw new BusinessException("该慢病档案已产生 " + plans + " 条随访计划，不支持删除；如已结束管理，请将管理状态置为「已结案」");
        }
        removeById(id);
    }

    @Override
    public List<ChronicDisease> listByResident(String residentId) {
        return list(new LambdaQueryWrapper<ChronicDisease>()
                .eq(ChronicDisease::getResidentId, residentId)
                .orderByDesc(ChronicDisease::getDiagnoseDate));
    }

    private void fillResident(List<ChronicDisease> records) {
        if (records.isEmpty()) {
            return;
        }
        List<String> ids = records.stream().map(ChronicDisease::getResidentId).distinct().toList();
        Map<String, Resident> map = residentMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Resident::getId, Function.identity()));
        for (ChronicDisease record : records) {
            Resident resident = map.get(record.getResidentId());
            if (resident != null) {
                record.setResidentName(resident.getName());
                record.setArchiveNo(resident.getArchiveNo());
                record.setGender(resident.getGender());
            }
        }
    }
}
