package com.community.health.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.community.health.dto.LogQuery;
import com.community.health.entity.SysLog;

public interface SysLogService extends IService<SysLog> {

    IPage<SysLog> pageQuery(LogQuery query);
}
