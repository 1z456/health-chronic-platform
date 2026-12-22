package com.community.health.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.community.health.common.BusinessException;
import com.community.health.common.UserContext;
import com.community.health.dto.AlertQuery;
import com.community.health.dto.HandleAlertRequest;
import com.community.health.entity.HealthAlert;
import com.community.health.entity.Resident;
import com.community.health.mapper.HealthAlertMapper;
import com.community.health.mapper.ResidentMapper;
import com.community.health.service.AlertService;
import com.community.health.util.IndicatorEvaluator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 健康预警服务
 */
@Service
public class AlertServiceImpl extends ServiceImpl<HealthAlertMapper, HealthAlert> implements AlertService {

    private final ResidentMapper residentMapper;

    public AlertServiceImpl(ResidentMapper residentMapper) {
        this.residentMapper = residentMapper;
    }

    @Override
    public IPage<HealthAlert> pageQuery(AlertQuery query) {
        LambdaQueryWrapper<HealthAlert> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(HealthAlert::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getAlertLevel())) {
            wrapper.eq(HealthAlert::getAlertLevel, query.getAlertLevel());
        }
        if (StringUtils.hasText(query.getSourceType())) {
            wrapper.eq(HealthAlert::getSourceType, query.getSourceType());
        }
        if (StringUtils.hasText(query.getResidentId())) {
            wrapper.eq(HealthAlert::getResidentId, query.getResidentId());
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
            wrapper.in(HealthAlert::getResidentId, ids);
        }
        // 待处置优先，其次已处置、已忽略（中文排序不可靠，显式指定顺序）
        wrapper.last("ORDER BY FIELD(status,'待处置','已处置','已忽略'), create_time DESC");

        Page<HealthAlert> page = page(new Page<>(query.getCurrent(), query.getSize()), wrapper);
        fillResident(page.getRecords());
        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(String id, HandleAlertRequest request) {
        HealthAlert alert = getById(id);
        if (alert == null) {
            throw new BusinessException("预警记录不存在");
        }
        if (!"待处置".equals(alert.getStatus())) {
            throw new BusinessException("该预警已处置，请勿重复操作");
        }
        if (!"已处置".equals(request.getStatus()) && !"已忽略".equals(request.getStatus())) {
            throw new BusinessException("处置结果只能是「已处置」或「已忽略」");
        }
        if ("已忽略".equals(request.getStatus()) && !StringUtils.hasText(request.getHandleRemark())) {
            throw new BusinessException("忽略预警时请填写原因说明");
        }
        alert.setStatus(request.getStatus());
        alert.setHandleUser(UserContext.getRealName());
        alert.setHandleTime(LocalDateTime.now());
        alert.setHandleRemark(request.getHandleRemark());
        updateById(alert);
    }

    @Override
    public long countPending() {
        return count(new LambdaQueryWrapper<HealthAlert>().eq(HealthAlert::getStatus, "待处置"));
    }

    @Override
    public void removeBySource(String sourceType, String sourceId) {
        remove(new LambdaQueryWrapper<HealthAlert>()
                .eq(HealthAlert::getSourceType, sourceType)
                .eq(HealthAlert::getSourceId, sourceId));
    }

    @Override
    public void createAlerts(String residentId, String sourceType, String sourceId,
                             List<IndicatorEvaluator.Abnormal> abnormals) {
        if (abnormals == null || abnormals.isEmpty()) {
            return;
        }
        List<HealthAlert> list = new ArrayList<>();
        for (IndicatorEvaluator.Abnormal item : abnormals) {
            HealthAlert alert = new HealthAlert();
            alert.setResidentId(residentId);
            alert.setSourceType(sourceType);
            alert.setSourceId(sourceId);
            alert.setIndicator(item.indicator());
            alert.setIndicatorValue(item.value());
            alert.setReferenceRange(item.reference());
            alert.setAlertLevel(item.level());
            alert.setStatus("待处置");
            list.add(alert);
        }
        saveBatch(list);
    }

    private void fillResident(List<HealthAlert> records) {
        if (records.isEmpty()) {
            return;
        }
        List<String> ids = records.stream().map(HealthAlert::getResidentId).distinct().toList();
        Map<String, Resident> map = residentMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Resident::getId, Function.identity()));
        for (HealthAlert record : records) {
            Resident resident = map.get(record.getResidentId());
            if (resident != null) {
                record.setResidentName(resident.getName());
                record.setArchiveNo(resident.getArchiveNo());
            }
        }
    }
}
