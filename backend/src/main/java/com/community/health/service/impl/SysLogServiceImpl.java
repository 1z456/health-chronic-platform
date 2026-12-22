package com.community.health.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.community.health.dto.LogQuery;
import com.community.health.entity.SysLog;
import com.community.health.mapper.SysLogMapper;
import com.community.health.service.SysLogService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 操作日志服务
 */
@Service
public class SysLogServiceImpl extends ServiceImpl<SysLogMapper, SysLog> implements SysLogService {

    @Override
    public IPage<SysLog> pageQuery(LogQuery query) {
        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String kw = query.getKeyword().trim();
            wrapper.and(w -> w.like(SysLog::getUsername, kw).or().like(SysLog::getContent, kw));
        }
        if (StringUtils.hasText(query.getOperationType())) {
            wrapper.eq(SysLog::getOperationType, query.getOperationType());
        }
        if (query.getStartDate() != null) {
            wrapper.ge(SysLog::getCreateTime, query.getStartDate().atStartOfDay());
        }
        if (query.getEndDate() != null) {
            wrapper.lt(SysLog::getCreateTime, query.getEndDate().plusDays(1).atStartOfDay());
        }
        wrapper.orderByDesc(SysLog::getCreateTime);
        return page(new Page<>(query.getCurrent(), query.getSize()), wrapper);
    }
}
