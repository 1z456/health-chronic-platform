package com.community.health.aspect;

import com.community.health.common.LoginUser;
import com.community.health.common.UserContext;
import com.community.health.entity.SysLog;
import com.community.health.mapper.SysLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 操作日志切面：记录操作人、模块、类型、请求地址、IP 与耗时
 */
@Aspect
@Component
public class OpLogAspect {

    private static final Logger log = LoggerFactory.getLogger(OpLogAspect.class);

    private final SysLogMapper sysLogMapper;

    public OpLogAspect(SysLogMapper sysLogMapper) {
        this.sysLogMapper = sysLogMapper;
    }

    @Around("@annotation(opLog)")
    public Object around(ProceedingJoinPoint point, OpLog opLog) throws Throwable {
        long start = System.currentTimeMillis();
        boolean success = true;
        String error = null;
        try {
            return point.proceed();
        } catch (Throwable e) {
            success = false;
            error = e.getMessage();
            throw e;
        } finally {
            try {
                saveLog(opLog, System.currentTimeMillis() - start, success, error);
            } catch (Exception e) {
                // 日志记录失败不影响主流程
                log.warn("操作日志写入失败: {}", e.getMessage());
            }
        }
    }

    private void saveLog(OpLog opLog, long cost, boolean success, String error) {
        SysLog entity = new SysLog();
        LoginUser user = UserContext.get();
        entity.setUserId(user == null ? null : user.getId());
        entity.setUsername(user == null ? "匿名" : user.getUsername());
        entity.setModule(opLog.module());
        entity.setOperationType(opLog.type());
        entity.setContent(opLog.module() + " - " + opLog.type() + (success ? "" : "，失败原因：" + error));
        entity.setCostTime(cost);
        entity.setStatus(success ? 1 : 0);

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            entity.setRequestUrl(request.getRequestURI());
            entity.setRequestMethod(request.getMethod());
            entity.setIp(clientIp(request));
        }
        sysLogMapper.insert(entity);
    }

    private String clientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip != null && ip.contains(",") ? ip.split(",")[0].trim() : ip;
    }
}
