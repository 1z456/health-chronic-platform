package com.community.health.dto;

import com.community.health.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AlertQuery extends PageQuery {
    private String keyword;
    private String status;
    private String alertLevel;
    private String sourceType;
    private String residentId;
}
