package com.community.health.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.community.health.common.BusinessException;
import com.community.health.dto.ResidentQuery;
import com.community.health.entity.ChronicDisease;
import com.community.health.entity.FollowupPlan;
import com.community.health.entity.FollowupRecord;
import com.community.health.entity.HealthAlert;
import com.community.health.entity.InterventionRecord;
import com.community.health.entity.PhysicalExam;
import com.community.health.entity.Resident;
import com.community.health.mapper.ChronicDiseaseMapper;
import com.community.health.mapper.FollowupPlanMapper;
import com.community.health.mapper.FollowupRecordMapper;
import com.community.health.mapper.HealthAlertMapper;
import com.community.health.mapper.InterventionRecordMapper;
import com.community.health.mapper.PhysicalExamMapper;
import com.community.health.mapper.ResidentMapper;
import com.community.health.service.ResidentService;
import com.community.health.vo.ResidentDetailVO;
import com.community.health.vo.TrendPointVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 居民健康档案服务
 */
@Service
public class ResidentServiceImpl extends ServiceImpl<ResidentMapper, Resident> implements ResidentService {

    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("yyyyMM");

    private final PhysicalExamMapper examMapper;
    private final ChronicDiseaseMapper chronicMapper;
    private final FollowupPlanMapper planMapper;
    private final FollowupRecordMapper recordMapper;
    private final InterventionRecordMapper interventionMapper;
    private final HealthAlertMapper alertMapper;

    public ResidentServiceImpl(PhysicalExamMapper examMapper, ChronicDiseaseMapper chronicMapper,
                               FollowupPlanMapper planMapper, FollowupRecordMapper recordMapper,
                               InterventionRecordMapper interventionMapper, HealthAlertMapper alertMapper) {
        this.examMapper = examMapper;
        this.chronicMapper = chronicMapper;
        this.planMapper = planMapper;
        this.recordMapper = recordMapper;
        this.interventionMapper = interventionMapper;
        this.alertMapper = alertMapper;
    }

    @Override
    public IPage<Resident> pageQuery(ResidentQuery query) {
        LambdaQueryWrapper<Resident> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String kw = query.getKeyword().trim();
            wrapper.and(w -> w.like(Resident::getName, kw)
                    .or().like(Resident::getArchiveNo, kw)
                    .or().like(Resident::getIdCard, kw)
                    .or().like(Resident::getPhone, kw));
        }
        if (query.getGender() != null) {
            wrapper.eq(Resident::getGender, query.getGender());
        }
        if (StringUtils.hasText(query.getHealthTag())) {
            wrapper.like(Resident::getHealthTags, query.getHealthTag());
        }
        wrapper.orderByDesc(Resident::getCreateTime);
        return page(new Page<>(query.getCurrent(), query.getSize()), wrapper);
    }

    @Override
    public ResidentDetailVO detail(String id) {
        Resident resident = getById(id);
        if (resident == null) {
            throw new BusinessException("居民档案不存在或已删除");
        }
        ResidentDetailVO vo = new ResidentDetailVO();
        vo.setResident(resident);

        List<PhysicalExam> exams = examMapper.selectList(new LambdaQueryWrapper<PhysicalExam>()
                .eq(PhysicalExam::getResidentId, id)
                .orderByDesc(PhysicalExam::getExamDate));
        vo.setExams(exams);
        vo.setChronics(chronicMapper.selectList(new LambdaQueryWrapper<ChronicDisease>()
                .eq(ChronicDisease::getResidentId, id)
                .orderByDesc(ChronicDisease::getDiagnoseDate)));
        vo.setPlans(planMapper.selectList(new LambdaQueryWrapper<FollowupPlan>()
                .eq(FollowupPlan::getResidentId, id)
                .orderByDesc(FollowupPlan::getCreateTime)));
        vo.setRecords(recordMapper.selectList(new LambdaQueryWrapper<FollowupRecord>()
                .eq(FollowupRecord::getResidentId, id)
                .orderByDesc(FollowupRecord::getFollowupDate)));
        vo.setInterventions(interventionMapper.selectList(new LambdaQueryWrapper<InterventionRecord>()
                .eq(InterventionRecord::getResidentId, id)
                .orderByDesc(InterventionRecord::getInterventionDate)));
        vo.setAlerts(alertMapper.selectList(new LambdaQueryWrapper<HealthAlert>()
                .eq(HealthAlert::getResidentId, id)
                .orderByDesc(HealthAlert::getCreateTime)));

        List<TrendPointVO> trend = new ArrayList<>();
        List<PhysicalExam> asc = new ArrayList<>(exams);
        asc.sort((a, b) -> a.getExamDate().compareTo(b.getExamDate()));
        for (PhysicalExam exam : asc) {
            TrendPointVO point = new TrendPointVO();
            point.setExamDate(exam.getExamDate());
            point.setSbp(exam.getSbp());
            point.setDbp(exam.getDbp());
            point.setFbg(exam.getFbg());
            point.setHba1c(exam.getHba1c());
            point.setTc(exam.getTc());
            point.setTg(exam.getTg());
            point.setBmi(exam.getBmi());
            point.setWeight(exam.getWeight());
            point.setAbnormalFlag(exam.getAbnormalFlag());
            trend.add(point);
        }
        vo.setTrend(trend);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createResident(Resident resident) {
        resident.setId(null);
        if (!StringUtils.hasText(resident.getIdCard())) {
            resident.setIdCard(null);
        }
        if (StringUtils.hasText(resident.getIdCard()) && existsIdCard(resident.getIdCard(), null)) {
            throw new BusinessException("身份证号已存在，请勿重复建档");
        }
        // 档案编号唯一性由数据库唯一索引兜底，冲突时重试生成
        for (int i = 0; i < 3; i++) {
            resident.setArchiveNo(generateArchiveNo());
            try {
                save(resident);
                return resident.getId();
            } catch (org.springframework.dao.DuplicateKeyException e) {
                if (i == 2) {
                    throw new BusinessException("档案编号生成冲突，请重试");
                }
            }
        }
        return resident.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateResident(Resident resident) {
        if (resident.getId() == null || getById(resident.getId()) == null) {
            throw new BusinessException("居民档案不存在");
        }
        if (!StringUtils.hasText(resident.getIdCard())) {
            resident.setIdCard(null);
        }
        if (StringUtils.hasText(resident.getIdCard()) && existsIdCard(resident.getIdCard(), resident.getId())) {
            throw new BusinessException("身份证号已被其他居民使用");
        }
        // 档案编号不允许修改
        resident.setArchiveNo(null);
        updateById(resident);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteResident(String id) {
        Resident resident = getById(id);
        if (resident == null) {
            throw new BusinessException("居民档案不存在");
        }
        // 居民档案是健康数据的主数据，一旦产生体检、慢病、随访等数据即不允许删除，避免留下孤儿记录
        long exams = examMapper.selectCount(new LambdaQueryWrapper<PhysicalExam>()
                .eq(PhysicalExam::getResidentId, id));
        long chronics = chronicMapper.selectCount(new LambdaQueryWrapper<ChronicDisease>()
                .eq(ChronicDisease::getResidentId, id));
        long plans = planMapper.selectCount(new LambdaQueryWrapper<FollowupPlan>()
                .eq(FollowupPlan::getResidentId, id));
        long records = recordMapper.selectCount(new LambdaQueryWrapper<FollowupRecord>()
                .eq(FollowupRecord::getResidentId, id));
        long interventions = interventionMapper.selectCount(new LambdaQueryWrapper<InterventionRecord>()
                .eq(InterventionRecord::getResidentId, id));
        long alerts = alertMapper.selectCount(new LambdaQueryWrapper<HealthAlert>()
                .eq(HealthAlert::getResidentId, id));
        if (exams + chronics + plans + records + interventions + alerts > 0) {
            throw new BusinessException("该居民已有健康档案数据（体检/慢病/随访/预警），不支持删除；如已迁出请修改健康标签或备注");
        }
        removeById(id);
    }

    @Override
    public List<Map<String, Object>> options(String keyword) {
        LambdaQueryWrapper<Resident> wrapper = new LambdaQueryWrapper<Resident>()
                .select(Resident::getId, Resident::getName, Resident::getArchiveNo, Resident::getPhone, Resident::getGender);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Resident::getName, keyword).or().like(Resident::getArchiveNo, keyword));
        }
        wrapper.orderByDesc(Resident::getCreateTime).last("limit 30");
        List<Map<String, Object>> result = new ArrayList<>();
        for (Resident r : list(wrapper)) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", r.getId());
            item.put("name", r.getName());
            item.put("archiveNo", r.getArchiveNo());
            item.put("phone", r.getPhone());
            item.put("gender", r.getGender());
            result.add(item);
        }
        return result;
    }

    @Override
    public Resident getByArchiveNo(String archiveNo) {
        if (!StringUtils.hasText(archiveNo)) {
            return null;
        }
        return getOne(new LambdaQueryWrapper<Resident>().eq(Resident::getArchiveNo, archiveNo.trim()), false);
    }

    private boolean existsIdCard(String idCard, String excludeId) {
        LambdaQueryWrapper<Resident> wrapper = new LambdaQueryWrapper<Resident>()
                .eq(Resident::getIdCard, idCard);
        if (excludeId != null) {
            wrapper.ne(Resident::getId, excludeId);
        }
        return count(wrapper) > 0;
    }

    /**
     * 档案编号规则：JK + yyyyMM + 4 位流水号
     */
    private String generateArchiveNo() {
        String prefix = "JK" + LocalDate.now().format(MONTH);
        String max = baseMapper.selectMaxArchiveNo(prefix);
        int seq = 1;
        if (StringUtils.hasText(max) && max.length() > prefix.length()) {
            try {
                seq = Integer.parseInt(max.substring(prefix.length())) + 1;
            } catch (NumberFormatException ignored) {
                seq = 1;
            }
        }
        return prefix + String.format("%04d", seq);
    }
}
