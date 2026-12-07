package com.iot.iotland.dashboard.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;

import com.iot.iotland.dashboard.dto.DashboardDTO;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DashboardMapper {
    DashboardDTO getSummary(@Param("filter") String filter);

    List<Map<String, Object>> getUserByRole();

    Map<String, Object> getUserStatus();

    List<Map<String, Object>> getUserMonthly();

    List<Map<String, Object>> getDomainByUser();

    List<Map<String, Object>> getDomainMonthly();

    Map<String, Object> getSensorStatus(@Param("filter") String filter);

    List<Map<String, Object>> getSensorMonthly();

    List<Map<String, Object>> getSensorByDomain();

    List<Map<String, Object>> getSoilType();

    Map<String, Object> getBatteryDistribution(@Param("filter") String filter);

    List<Map<String, Object>> getSoilQualityDistribution(@Param("filter") String filter);

    Map<String, Object> getPumpStatistics(@Param("filter") String filter);

    List<Map<String, Object>> getRecentReadings();

    List<Map<String, Object>> getTopDomainsByArea(@Param("filter") String filter);

    Map<String, Object> getMaintenanceNeeded();

    List<Map<String, Object>> getAvgMetricsBySoilType();

    List<Map<String, Object>> getTopUsersBySensors();

}
