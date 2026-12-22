package com.community.health.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class DashboardVO {

    private long residentTotal;
    private long chronicTotal;
    private long examTotal;
    private long newResidentMonth;
    private long alertPending;
    private long plansDueMonth;
    private long followupDoneMonth;
    /** 本月随访完成率（百分比） */
    private BigDecimal followupRate;

    private List<NameValueVO> diseaseDistribution = new ArrayList<>();
    private List<MonthStat> followupTrend = new ArrayList<>();
    private List<ControlStat> controlCompare = new ArrayList<>();
    private List<NameValueVO> abnormalTop = new ArrayList<>();

    @Data
    public static class MonthStat {
        private String month;
        private long due;
        private long done;
        private BigDecimal rate;
    }

    @Data
    public static class ControlStat {
        private String disease;
        private long controlled;
        private long uncontrolled;
        private BigDecimal rate;
    }
}
