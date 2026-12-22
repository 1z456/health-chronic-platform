package com.community.health.dto;

import com.community.health.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PlanQuery extends PageQuery {
    private String keyword;
    private String status;
    private String diseaseType;
    private String doctorName;
    private String residentId;
    /** 仅查看 7 天内到期计划 */
    private Boolean due;
}
