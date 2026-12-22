package com.community.health.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 统计看板 Mapper，复杂聚合 SQL 统一维护在 StatsMapper.xml
 */
@Mapper
public interface StatsMapper {

    long countResidents();

    long countNewResidents(@Param("start") LocalDate start, @Param("end") LocalDate end);

    long countChronicPatients(@Param("diseaseType") String diseaseType);

    long countPendingAlerts();

    long countExams();

    long countAbnormalExams(@Param("start") LocalDate start, @Param("end") LocalDate end);

    long countPlansDue(@Param("start") LocalDate start, @Param("end") LocalDate end);

    long countFollowupDone(@Param("start") LocalDate start, @Param("end") LocalDate end);

    List<Map<String, Object>> diseaseDistribution(@Param("diseaseType") String diseaseType);

    List<Map<String, Object>> followupDueByMonth(@Param("start") LocalDate start);

    List<Map<String, Object>> followupDoneByMonth(@Param("start") LocalDate start);

    List<Map<String, Object>> controlCompare();

    List<Map<String, Object>> abnormalTop(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
