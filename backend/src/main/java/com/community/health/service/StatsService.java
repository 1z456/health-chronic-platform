package com.community.health.service;

import com.community.health.vo.DashboardVO;

import java.time.LocalDate;

public interface StatsService {

    DashboardVO dashboard(LocalDate startDate, LocalDate endDate, String diseaseType);
}
