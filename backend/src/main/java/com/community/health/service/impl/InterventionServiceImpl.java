package com.community.health.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.community.health.common.BusinessException;
import com.community.health.common.UserContext;
import com.community.health.entity.InterventionRecord;
import com.community.health.mapper.InterventionRecordMapper;
import com.community.health.service.InterventionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

/**
 * 干预措施服务
 */
@Service
public class InterventionServiceImpl extends ServiceImpl<InterventionRecordMapper, InterventionRecord>
        implements InterventionService {

    @Override
    public List<InterventionRecord> listByResident(String residentId) {
        return list(new LambdaQueryWrapper<InterventionRecord>()
                .eq(InterventionRecord::getResidentId, residentId)
                .orderByDesc(InterventionRecord::getInterventionDate));
    }

    @Override
    public List<InterventionRecord> listByFollowup(String followupId) {
        return list(new LambdaQueryWrapper<InterventionRecord>()
                .eq(InterventionRecord::getFollowupId, followupId)
                .orderByDesc(InterventionRecord::getInterventionDate));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createIntervention(InterventionRecord record) {
        record.setId(null);
        if (!StringUtils.hasText(record.getResidentId())) {
            throw new BusinessException("请选择居民");
        }
        if (!StringUtils.hasText(record.getContent())) {
            throw new BusinessException("干预内容不能为空");
        }
        if (record.getInterventionDate() == null) {
            record.setInterventionDate(LocalDate.now());
        }
        if (!StringUtils.hasText(record.getDoctorName())) {
            record.setDoctorName(UserContext.getRealName());
        }
        save(record);
        return record.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteIntervention(String id) {
        removeById(id);
    }
}
