package com.community.health.service.impl;

import com.community.health.mapper.StatsMapper;
import com.community.health.service.StatsService;
import com.community.health.vo.DashboardVO;
import com.community.health.vo.NameValueVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计分析服务：看板全部指标来自数据库聚合，前端不做二次计算
 */
@Service
public class StatsServiceImpl implements StatsService {

    private final StatsMapper statsMapper;

    public StatsServiceImpl(StatsMapper statsMapper) {
        this.statsMapper = statsMapper;
    }

    @Override
    public DashboardVO dashboard(LocalDate startDate, LocalDate endDate, String diseaseType) {
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate monthEnd = today.withDayOfMonth(today.lengthOfMonth());

        DashboardVO vo = new DashboardVO();
        vo.setResidentTotal(statsMapper.countResidents());
        vo.setChronicTotal(statsMapper.countChronicPatients(diseaseType));
        vo.setExamTotal(statsMapper.countExams());
        vo.setNewResidentMonth(statsMapper.countNewResidents(monthStart, monthEnd));
        vo.setAlertPending(statsMapper.countPendingAlerts());

        long due = statsMapper.countPlansDue(monthStart, monthEnd);
        long done = statsMapper.countFollowupDone(monthStart, monthEnd);
        vo.setPlansDueMonth(due);
        vo.setFollowupDoneMonth(done);
        vo.setFollowupRate(rate(done, due));

        // 慢病病种分布
        List<NameValueVO> distribution = new ArrayList<>();
        for (Map<String, Object> row : statsMapper.diseaseDistribution(diseaseType)) {
            distribution.add(new NameValueVO(str(row.get("name")), toLong(row.get("value"))));
        }
        vo.setDiseaseDistribution(distribution);

        // 近十二个月随访完成率
        LocalDate trendStart = today.withDayOfMonth(1).minusMonths(11);
        Map<String, Long> dueMap = toMonthMap(statsMapper.followupDueByMonth(trendStart));
        Map<String, Long> doneMap = toMonthMap(statsMapper.followupDoneByMonth(trendStart));
        for (int i = 0; i < 12; i++) {
            YearMonth ym = YearMonth.from(trendStart).plusMonths(i);
            String key = ym.toString();
            long mDue = dueMap.getOrDefault(key, 0L);
            long mDone = doneMap.getOrDefault(key, 0L);
            DashboardVO.MonthStat stat = new DashboardVO.MonthStat();
            stat.setMonth(key);
            stat.setDue(mDue);
            stat.setDone(mDone);
            stat.setRate(rate(mDone, mDue));
            vo.getFollowupTrend().add(stat);
        }

        // 血压血糖控制情况
        for (Map<String, Object> row : statsMapper.controlCompare()) {
            DashboardVO.ControlStat stat = new DashboardVO.ControlStat();
            stat.setDisease(str(row.get("disease")));
            stat.setControlled(toLong(row.get("controlled")));
            stat.setUncontrolled(toLong(row.get("uncontrolled")));
            stat.setRate(rate(stat.getControlled(), stat.getControlled() + stat.getUncontrolled()));
            vo.getControlCompare().add(stat);
        }

        // 异常指标 TOP
        List<NameValueVO> top = new ArrayList<>();
        for (Map<String, Object> row : statsMapper.abnormalTop(startDate, endDate)) {
            top.add(new NameValueVO(str(row.get("name")), toLong(row.get("value"))));
        }
        if (vo.getAbnormalTop() == null) {
            vo.setAbnormalTop(new ArrayList<>());
        }
        vo.getAbnormalTop().addAll(top);
        return vo;
    }

    private Map<String, Long> toMonthMap(List<Map<String, Object>> rows) {
        Map<String, Long> map = new HashMap<>();
        for (Map<String, Object> row : rows) {
            map.put(str(row.get("month")), toLong(row.get("total")));
        }
        return map;
    }

    private BigDecimal rate(long part, long total) {
        if (total <= 0) {
            return BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(part * 100.0 / total).setScale(1, RoundingMode.HALF_UP);
    }

    private String str(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private long toLong(Object value) {
        if (value == null) {
            return 0L;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}
