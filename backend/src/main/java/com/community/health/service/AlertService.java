package com.community.health.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.community.health.dto.AlertQuery;
import com.community.health.dto.HandleAlertRequest;
import com.community.health.entity.HealthAlert;
import com.community.health.util.IndicatorEvaluator;

import java.util.List;

public interface AlertService extends IService<HealthAlert> {

    IPage<HealthAlert> pageQuery(AlertQuery query);

    void handle(String id, HandleAlertRequest request);

    long countPending();

    /** 删除指定来源的旧预警，用于体检/随访数据修改后重新生成 */
    void removeBySource(String sourceType, String sourceId);

    /** 根据异常指标批量生成预警 */
    void createAlerts(String residentId, String sourceType, String sourceId, List<IndicatorEvaluator.Abnormal> abnormals);
}
