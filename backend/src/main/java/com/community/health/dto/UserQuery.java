package com.community.health.dto;

import com.community.health.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserQuery extends PageQuery {
    private String keyword;
    private String roleCode;
    private Integer status;
}
