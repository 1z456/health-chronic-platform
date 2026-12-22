package com.community.health.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TrendPointVO {
    private LocalDate examDate;
    private Integer sbp;
    private Integer dbp;
    private BigDecimal fbg;
    private BigDecimal hba1c;
    private BigDecimal tc;
    private BigDecimal tg;
    private BigDecimal bmi;
    private BigDecimal weight;
    private Integer abnormalFlag;
}
