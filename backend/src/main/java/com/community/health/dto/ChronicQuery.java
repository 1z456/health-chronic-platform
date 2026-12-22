package com.community.health.dto;

import com.community.health.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ChronicQuery extends PageQuery {
    private String keyword;
    private String diseaseType;
    private String grade;
    private String manageStatus;
    private String residentId;
}
