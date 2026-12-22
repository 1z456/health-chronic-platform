package com.community.health.util;

import com.community.health.entity.PhysicalExam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 体检/随访指标参考范围判定器
 * 依据《国家基本公共卫生服务规范》常用参考值，异常项按高/中/低三级预警
 */
@Component
public class IndicatorEvaluator {

    /** 单个异常指标 */
    public record Abnormal(String indicator, String value, String reference, String level) {
    }

    public static final String LEVEL_HIGH = "高";
    public static final String LEVEL_MID = "中";
    public static final String LEVEL_LOW = "低";

    /**
     * 根据体检记录计算 BMI（保留 1 位小数）
     */
    public BigDecimal calcBmi(BigDecimal heightCm, BigDecimal weightKg) {
        if (heightCm == null || weightKg == null
                || heightCm.compareTo(BigDecimal.ZERO) <= 0 || weightKg.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        BigDecimal heightM = heightCm.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        return weightKg.divide(heightM.multiply(heightM), 1, RoundingMode.HALF_UP);
    }

    public List<Abnormal> evaluate(PhysicalExam exam) {
        return evaluate(exam.getSbp(), exam.getDbp(), exam.getFbg(), exam.getHba1c(),
                exam.getTc(), exam.getTg(), exam.getLdl(), exam.getBmi());
    }

    /**
     * 统一判定入口：任一指标为空则跳过该项
     */
    public List<Abnormal> evaluate(Integer sbp, Integer dbp, BigDecimal fbg, BigDecimal hba1c,
                                   BigDecimal tc, BigDecimal tg, BigDecimal ldl, BigDecimal bmi) {
        List<Abnormal> list = new ArrayList<>();

        if (sbp != null) {
            if (sbp >= 160) {
                list.add(new Abnormal("收缩压偏高", sbp + " mmHg", "90-139 mmHg", LEVEL_HIGH));
            } else if (sbp >= 140) {
                list.add(new Abnormal("收缩压偏高", sbp + " mmHg", "90-139 mmHg", LEVEL_MID));
            } else if (sbp < 90) {
                list.add(new Abnormal("收缩压偏低", sbp + " mmHg", "90-139 mmHg", LEVEL_MID));
            }
        }
        if (dbp != null) {
            if (dbp >= 100) {
                list.add(new Abnormal("舒张压偏高", dbp + " mmHg", "60-89 mmHg", LEVEL_HIGH));
            } else if (dbp >= 90) {
                list.add(new Abnormal("舒张压偏高", dbp + " mmHg", "60-89 mmHg", LEVEL_MID));
            } else if (dbp < 60) {
                list.add(new Abnormal("舒张压偏低", dbp + " mmHg", "60-89 mmHg", LEVEL_LOW));
            }
        }
        if (fbg != null) {
            if (fbg.compareTo(new BigDecimal("9.0")) >= 0) {
                list.add(new Abnormal("空腹血糖偏高", fbg + " mmol/L", "3.9-6.1 mmol/L", LEVEL_HIGH));
            } else if (fbg.compareTo(new BigDecimal("7.0")) >= 0) {
                list.add(new Abnormal("空腹血糖偏高", fbg + " mmol/L", "3.9-6.1 mmol/L", LEVEL_MID));
            } else if (fbg.compareTo(new BigDecimal("6.1")) > 0) {
                list.add(new Abnormal("空腹血糖偏高", fbg + " mmol/L", "3.9-6.1 mmol/L", LEVEL_LOW));
            }
        }
        if (hba1c != null) {
            if (hba1c.compareTo(new BigDecimal("8.0")) >= 0) {
                list.add(new Abnormal("糖化血红蛋白偏高", hba1c + " %", "4.0-6.0 %", LEVEL_HIGH));
            } else if (hba1c.compareTo(new BigDecimal("6.5")) >= 0) {
                list.add(new Abnormal("糖化血红蛋白偏高", hba1c + " %", "4.0-6.0 %", LEVEL_MID));
            }
        }
        if (tc != null) {
            if (tc.compareTo(new BigDecimal("6.2")) >= 0) {
                list.add(new Abnormal("总胆固醇偏高", tc + " mmol/L", "<5.2 mmol/L", LEVEL_MID));
            } else if (tc.compareTo(new BigDecimal("5.2")) >= 0) {
                list.add(new Abnormal("总胆固醇偏高", tc + " mmol/L", "<5.2 mmol/L", LEVEL_LOW));
            }
        }
        if (tg != null) {
            if (tg.compareTo(new BigDecimal("2.3")) >= 0) {
                list.add(new Abnormal("甘油三酯偏高", tg + " mmol/L", "<1.7 mmol/L", LEVEL_MID));
            } else if (tg.compareTo(new BigDecimal("1.7")) >= 0) {
                list.add(new Abnormal("甘油三酯偏高", tg + " mmol/L", "<1.7 mmol/L", LEVEL_LOW));
            }
        }
        if (ldl != null) {
            if (ldl.compareTo(new BigDecimal("4.1")) >= 0) {
                list.add(new Abnormal("低密度脂蛋白偏高", ldl + " mmol/L", "<3.4 mmol/L", LEVEL_MID));
            } else if (ldl.compareTo(new BigDecimal("3.4")) >= 0) {
                list.add(new Abnormal("低密度脂蛋白偏高", ldl + " mmol/L", "<3.4 mmol/L", LEVEL_LOW));
            }
        }
        if (bmi != null) {
            if (bmi.compareTo(new BigDecimal("28")) >= 0) {
                list.add(new Abnormal("体重超标", bmi + " kg/m²", "18.5-23.9 kg/m²", LEVEL_MID));
            } else if (bmi.compareTo(new BigDecimal("24")) >= 0) {
                list.add(new Abnormal("体重超标", bmi + " kg/m²", "18.5-23.9 kg/m²", LEVEL_LOW));
            }
        }
        return list;
    }

    /** 取全部异常项中的最高预警等级 */
    public String maxLevel(List<Abnormal> list) {
        return list.stream()
                .map(Abnormal::level)
                .min(Comparator.comparingInt(this::levelWeight))
                .orElse(LEVEL_LOW);
    }

    private int levelWeight(String level) {
        return switch (level) {
            case LEVEL_HIGH -> 0;
            case LEVEL_MID -> 1;
            default -> 2;
        };
    }
}
